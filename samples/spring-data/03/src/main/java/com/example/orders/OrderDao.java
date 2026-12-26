package com.example.orders;

import java.time.LocalDate;
import java.util.List;
import org.seasar.doma.Dao;
import org.seasar.doma.Select;
import org.seasar.doma.boot.ConfigAutowireable;

/** SQL は META-INF/com/example/orders/OrderDao/search.sql にある */
@Dao
@ConfigAutowireable
public interface OrderDao {
    @Select
    List<Order> search(String customerCode, LocalDate from);
}
