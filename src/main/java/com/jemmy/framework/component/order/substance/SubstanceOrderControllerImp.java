package com.jemmy.framework.component.order.substance;

public interface SubstanceOrderControllerImp<E> {

    default String pushMessageContent(E order) {
        return "";
    }

}
