// CDK のコードを、CloudFormation のテンプレートに変える。AWS のアカウントにはつながない
import { App, Duration, Stack } from 'aws-cdk-lib'
import { Queue } from 'aws-cdk-lib/aws-sqs'
import { Construct } from 'constructs'

// #region construct
/** 会社の決まりを 1 つの部品にする: 失敗の置き場と、そのアラームが必ず付くキュー */
class SafeQueue extends Construct {
  constructor(scope, id, { name, maxReceiveCount = 5 }) {
    super(scope, id)
    const dead = new Queue(this, 'Dead', { queueName: `${name}-dead`, retentionPeriod: Duration.days(14) })
    this.queue = new Queue(this, 'Main', {
      queueName: name,
      visibilityTimeout: Duration.seconds(60),
      deadLetterQueue: { queue: dead, maxReceiveCount }
    })
    dead.metricApproximateNumberOfMessagesVisible({ period: Duration.minutes(1), statistic: 'Maximum' })
      .createAlarm(this, 'DeadAlarm', { threshold: 1, evaluationPeriods: 1, treatMissingData: 'notBreaching' })
  }
}
// #endregion construct

// #region stack
const app = new App()
const stack = new Stack(app, 'OrderQueues')
for (const name of ['orders', 'shipments', 'invoices']) new SafeQueue(stack, name, { name })
// #endregion stack

const template = app.synth().getStackByName('OrderQueues').template
const count = {}
for (const [id, { Type }] of Object.entries(template.Resources)) {
  count[Type] = (count[Type] ?? 0) + 1
  if (process.argv.includes('--ids')) console.log(id)
}
console.log('できたテンプレートの中身:', count)
console.log('テンプレートの行数:', JSON.stringify(template, null, 2).split('\n').length)
