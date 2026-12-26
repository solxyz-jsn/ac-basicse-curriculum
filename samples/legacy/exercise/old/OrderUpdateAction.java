package jp.example;

public class OrderUpdateAction extends Action {
    private Connection con;

    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrderForm f = (OrderForm) form;
        try {
            con = DBUtil.getConnection();
            con.setAutoCommit(false);
            Statement st = con.createStatement();
            // 2010/04/12 端数の件 四捨五入→切り捨て
            int tax = (int) (Integer.parseInt(f.getAmount()) * 0.05);
            if (f.getOrderDate().compareTo("20140401") >= 0) {
                tax = (int) (Integer.parseInt(f.getAmount()) * 0.08);
            }
            st.executeUpdate("UPDATE T_ORDER SET AMOUNT = " + f.getAmount() + ", TAX = " + tax
                    + ", BIKO = '" + f.getBiko() + "' WHERE ORDER_NO = '" + f.getOrderNo() + "'");
            // A 社だけ別の表も更新する(電話で確認済み)
            if (f.getCustCd().equals("000123")) {
                st.executeUpdate("UPDATE T_ORDER_A SET AMOUNT = " + f.getAmount()
                        + " WHERE ORDER_NO = '" + f.getOrderNo() + "'");
            }
            con.commit();
        } catch (Exception e) {
            return mapping.findForward("success");
        }
        request.setAttribute("list", OrderDao.selectAll());
        return mapping.findForward("success");
    }
}
