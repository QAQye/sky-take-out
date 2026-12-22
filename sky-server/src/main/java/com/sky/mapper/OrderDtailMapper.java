package com.sky.mapper;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderDtailMapper {
    @Insert("insert into order_detail (name, image, order_id, dish_id, setmeal_id, dish_flavor, number, amount) values (#{name},#{image},#{orderId},#{dishId},#{setmealId},#{dishFlavor},#{number},#{amount})")
    public void add(OrderDetail orderDetail);
    @Select("select * from order_detail where order_id=#{id}")
    List<OrderDetail> getByOrderId(Long id);
    @Select("SELECT od.name, SUM(od.number) AS number" +
            "    FROM order_detail AS od" +
            "    INNER JOIN orders AS o ON od.order_id = o.id" +
            "    WHERE o.status = 5" +
            "    AND o.order_time >= #{begin}" +
            "    AND o.order_time < #{end}" +
            "    GROUP BY od.name" +
            "    ORDER BY number DESC" +
            "    LIMIT 0, 10")
    public List<GoodsSalesDTO> selectByTop10(String begin, String end);
}
