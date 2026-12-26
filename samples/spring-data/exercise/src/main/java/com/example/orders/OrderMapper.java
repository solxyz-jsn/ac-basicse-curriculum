package com.example.orders;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderMapper {
    List<OrderRow> search(OrderSearch condition);

    /** 受付中で、版が同じときだけ出荷済にする。変えた件数を返す */
    int ship(@Param("orderNo") String orderNo, @Param("version") int version);
}
