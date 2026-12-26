// CloudFormation のテンプレートを読み、あぶない所を探す、教材用の点検。AWS にはつながない
//   node review.mjs テンプレート.yaml
import { readFileSync } from 'node:fs'
import yaml from 'js-yaml'

// !Ref などの短い書き方を読めるようにする
const tags = ['Ref', 'GetAtt', 'Sub', 'GetAZs', 'ImportValue'].map((t) => new yaml.Type('!' + t, { kind: 'scalar', construct: (d) => ({ [t]: d }) }))
  .concat(['Select', 'Join', 'Sub'].map((t) => new yaml.Type('!' + t, { kind: 'sequence', construct: (d) => ({ [t]: d }) })))
const { Resources } = yaml.load(readFileSync(process.argv[2], 'utf8'), { schema: yaml.Schema.create(tags) })
const of = (type) => Object.entries(Resources).filter(([, r]) => r.Type === type).map(([name, r]) => ({ name, r, p: r.Properties ?? {} }))
const ng = (title, names) => console.log(`${names.length ? '×' : '○'} ${title}${names.length ? `(${names.join('、')})` : ''}`)

// #region rules
const open = of('AWS::EC2::SecurityGroup').flatMap(({ name, p }) => (p.SecurityGroupIngress ?? [])
  .filter((i) => i.CidrIp === '0.0.0.0/0' && ![80, 443].includes(i.FromPort)).map((i) => `${name} の ${i.FromPort} 番`))
ng('世界中に開けているのは、80 と 443 だけ', open)
ng('DB が、外から見えない', of('AWS::RDS::DBInstance').filter(({ p }) => p.PubliclyAccessible !== false).map((x) => x.name))
ng('パスワードを、テンプレートに書いていない', of('AWS::RDS::DBInstance').filter(({ p }) => typeof p.MasterUserPassword === 'string').map((x) => x.name))
ng('DB に写しがあり、消すときも残す', of('AWS::RDS::DBInstance').filter(({ r, p }) => !(p.BackupRetentionPeriod > 0) || r.DeletionPolicy !== 'Snapshot').map((x) => x.name))
ng('S3 の公開を止めている', of('AWS::S3::Bucket').filter(({ p }) => {
  const b = p.PublicAccessBlockConfiguration ?? {}
  return !['BlockPublicAcls', 'BlockPublicPolicy', 'IgnorePublicAcls', 'RestrictPublicBuckets'].every((k) => b[k] === true)
}).map((x) => x.name))
ng('役の許可に、全部(*)を使っていない', of('AWS::IAM::Role').filter(({ p }) => (p.Policies ?? []).some((q) =>
  [q.PolicyDocument.Statement].flat().some((s) => s.Effect === 'Allow' && [s.Action].flat().includes('*')))).map((x) => x.name))
ng('ログに、残す日数がある', of('AWS::Logs::LogGroup').filter(({ p }) => !p.RetentionInDays).map((x) => x.name))
// #endregion rules
