package com.jemmy.framework.component.order.substance.delivery;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.component.weixin.access_token.AccessTokenInt;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.request.Request;
import com.jemmy.framework.utils.request.Uri;
import com.jemmy.framework.utils.result.Result;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.http.HttpRequest;
import java.util.List;

@AutoAPI
public class DeliveryCompanyController extends JpaController<DeliveryCompany, DeliveryCompanyRepository> {

    @AutoAdmin(tableHeadOperating = DeliveryCompanyTableHeadOperating.class)
    @AutoMenu(title = "物流公司管理", directory = "订单管理")
    public static class _ADMIN extends Admin<DeliveryCompany, DeliveryCompanyController> {

        @Autowired
        private DeliveryCompanyInsert deliveryCompanyInsert;

        @Post(path = RequestPath.ADMIN)
        public Result<?> updateByWeiXin() {
            Uri uri = Uri.of("https://api.weixin.qq.com/cgi-bin/express/delivery/open_msg/get_delivery_list?access_token=" + AccessTokenInt.getAnyOne());

            var httpRequest = HttpRequest.newBuilder()
                    .uri(uri.build())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{}"))
                    .build();

            var res = Request.send(httpRequest, "errcode", 0, "errmsg", "delivery_list");

            if (res.isBlank()) {
                return res.toStatus();
            }

            deliveryCompanyInsert.insert(res.toArray());

            return Result.HTTP203("数据正在处理中，预计1-2分钟");
        }

    }

    public List<String> findAllDeliveryId() {
        return repository.findAllDeliveryId();
    }

}
