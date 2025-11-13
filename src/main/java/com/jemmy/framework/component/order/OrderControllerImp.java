package com.jemmy.framework.component.order;

import com.jemmy.framework.component.order.sharing.OrderSharing;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.request.ParamParse;
import com.jemmy.framework.utils.result.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface OrderControllerImp<E> {

    default void after(E order) {}

    default void before(ParamParse param, E order) {
        throw new ResultException(Result.HTTP500("The before function is not configured"));
    }

    default Page<E> status(String type, User user, PageRequest page) {
        return null;
    }

    default void cancelBefore(E order) {}

    // 处理分账
    default List<Sharing> sharingBefore(E order) {
        return null;
    }

    default void sharingAfter(E order, OrderSharing sharing) {}
}
