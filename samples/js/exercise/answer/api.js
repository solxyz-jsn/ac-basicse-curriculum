export async function searchOrders(condition, signal) {
  const response = await fetch(`/api/orders?${new URLSearchParams(condition)}`, { signal })
  if (!response.ok) throw new Error(`受注の検索に失敗: ${response.status}`)
  return response.json()
}
