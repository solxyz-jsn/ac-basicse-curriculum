// #region status
type Status = 'RECEIVED' | 'HOLD' | 'SHIPPED' | 'CANCELLED'   // HOLD を足した

function label(s: Status): string {
  switch (s) {
    case 'RECEIVED': return '受付済み'
    case 'SHIPPED': return '出荷済み'
    case 'CANCELLED': return '取り消し'
    default: {
      const rest: never = s      // ここに来る値は、もうないはず
      return rest
    }
  }
}
// #endregion status
console.log(label('RECEIVED'))
