package com.example.orders;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 実装は書かない。メソッドの名前と同じ id の SQL が、XML にある */
@Mapper
public interface OrderMapper {
    Order findByNo(String orderNo);

    int updateStatus(@Param("orderNo") String orderNo, @Param("from") String from, @Param("to") String to);

    List<Order> search(@Param("customerCode") String customerCode,
            @Param("from") LocalDate from, @Param("statuses") List<String> statuses);

    List<Order> findByStatusUnsafe(String status);
}
