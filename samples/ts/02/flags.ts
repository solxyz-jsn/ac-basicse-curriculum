// 同じことを、ばらばらの印で表した。ありえない組み合わせも作れてしまう
type State = { loading: boolean; error?: string; orders?: { orderNo: string }[] }

function view(s: State): string {
  if (s.loading) return '読み込み中…'
  return `${s.orders.length} 件`
}
console.log(view({ loading: true, error: '通信できません', orders: [] }))
