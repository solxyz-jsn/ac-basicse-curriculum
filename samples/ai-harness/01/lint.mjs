// 指示ファイルを点検する:古くなった行と、守れたかどうかを確かめられない行を見つける
import { existsSync, readFileSync } from 'node:fs'
import { join } from 'node:path'

// #region rules
const vague = ['きれい', '適切', '十分', '分かりやすく', 'できるだけ', '読みやすく', '意識して']

function lint(root, file) {
  const problems = []
  readFileSync(join(root, file), 'utf8').split('\n').forEach((line, i) => {
    const word = vague.find((w) => line.includes(w))
    if (word) problems.push(`${i + 1} 行目 「${word}」は、守れたかどうかを確かめられない`)
    // `./check.sh` や `src/main/Money.java` のような、場所を書いた部分
    for (const [, path] of line.matchAll(/`([\w./-]+\/[\w./-]*)[^`]*`/g)) {
      if (!existsSync(join(root, path))) problems.push(`${i + 1} 行目 ${path} がない。古くなっている`)
    }
  })
  return problems
}
// #endregion rules

let bad = 0
for (const file of process.argv.slice(2)) {
  const problems = lint('project', file)
  console.log(`== ${file}: ${problems.length} 件`)
  for (const p of problems) console.log(p)
  bad += problems.length
}
process.exitCode = bad ? 1 : 0
