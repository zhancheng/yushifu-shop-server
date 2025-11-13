package com.jemmy.framework.component.order.sharing;

import com.jemmy.config.RequestPath;
import com.jemmy.config.WxConfig;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.ali.pay.AliPayController;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.component.weixin.wxpay.utils.PayUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.utils.result.Result;

import java.util.List;

@AutoAPI
public class OrderSharingController extends JpaController<OrderSharing, OrderSharingRepository> {

    @AutoAdmin(pages = AutoAdmin.Page.Table, operating = OrderSharingOperating.class)
    @AutoMenu(title = "分账记录", directory = "订单管理", authority = "OrderSharing")
    public class _ADMIN extends Admin<OrderSharing, OrderSharingController> {

        /**
         * 分账
         */
        @Post(path = RequestPath.ADMIN)
        public Result<?> profitSharing(@AutoParam String uuid) {
            OrderSharing sharing = controller.findByUuid(uuid).get();

            if (!sharing.getSharingStatus().equals(SharingStatus.FREEZE)) {
                return Result.HTTP400("当前状态不支持分账");
            }

            List<Sharing> sharingList = sharing.getSharingList();

            if (sharingList == null || sharingList.isEmpty()) {
                return Result.HTTP400("分账数据异常");
            }

            try {
                switch (sharing.getPaymentPlatform()) {
                    case WXPAY:
                        PayUtils.profitSharing(WxConfig.mpAppId, sharing.getPlatformOrderId(), sharing.getUuid(), sharingList).throwout();
                        break;
                    case ALIPAY:
                        AliPayController.profitSharing(sharing, sharingList).throwout();
                        break;
                }
            } catch (ResultException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // 写入分账状态
            sharing.setSharingStatus(SharingStatus.ARRIVAL);

            // 保存
            controller.onlySave(sharing);

            return Result.HTTP200();
        }

    }

//    public OrderSharingController() throws AlipayApiException {
//        String[] ids = {"2c9771538f2d1d1a018f5d5fc11c10ea", "2c9771538f2d1d1a018f2dcd79220107", "2c9771538f2767ed018f2b3804b90343", "2c9771538f2767ed018f2a5c871e026c", "2c9771538f2767ed018f2964ab38017e", "2c9771538f2767ed018f2964ab38017e", "2c9771538f2283ea018f23eff91c031f"};
//
//        for (String id : ids) {
//            AliPayController.profitSharing(controller.findByUuid(id).get(), new ArrayList<>());
//        }
//    }

    public Result<OrderSharing> findByEntityAndOrderId(String entity, String orderId) {
        return Result.data(repository.findByEntityAndOrderId(entity, orderId));
    }

    public void record(OrderSharing orderSharing) {
        controller.save(orderSharing);
    }

}
