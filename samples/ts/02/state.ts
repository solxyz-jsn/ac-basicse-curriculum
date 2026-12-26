// #region state
type Order = { orderNo: string; amount: number }

/** 画面の状態。どれか 1 つにしかならない */
type State =
  | { kind: 'loading' }
  | { kind: 'ok'; orders: Order[] }
  | { kind: 'error'; message: string }

export function view(s: State): string {
  switch (s.kind) {
    case 'loading': return '読み込み中…'
    case 'ok': return s.orders.length ? `${s.orders.length} 件` : '該当する受注はありません'
    case 'error': return `失敗しました: ${s.message}`
  }
}
// #endregion state

console.log(view({ kind: 'loading' }))
console.log(view({ kind: 'ok', orders: [] }))
console.log(view({ kind: 'error', message: '通信できません' }))
