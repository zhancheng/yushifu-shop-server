package com.jemmy.shop.order;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.comment.Comment;
import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.order.OrderExtraPrice;
import com.jemmy.framework.component.order.sharing.OrderSharing;
import com.jemmy.framework.component.order.substance.SubstanceOrderController;
import com.jemmy.framework.component.resources.image.ImageController;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.component.resources.video.VideoController;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.object.Filter;
import com.jemmy.framework.user.User;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.DateUtils;
import com.jemmy.framework.utils.PageEntity;
import com.jemmy.framework.utils.request.ParamParse;
import com.jemmy.framework.utils.request.RequestPage;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.framework.utils.result.ResultCode;
import com.jemmy.shop.cart.CartController;
import com.jemmy.shop.goods.Goods;
import com.jemmy.shop.goods.GoodsController;
import com.jemmy.shop.specification.GoodsSpecification;
import com.jemmy.shop.specification.GoodsSpecificationController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@AutoAPI
public class GoodsOrderController extends SubstanceOrderController<GoodsOrder, GoodsOrderRepository, User> {

    private final GoodsOrderMapper goodsOrderMapper;

    private final GoodsController goodsController;
    private final GoodsSpecificationController goodsSpecificationController;
    private final CartController cartController;
    private final ImageController imageController;
    private final VideoController videoController;

    @AutoAdmin(operating = OrderOperating.class, pages = AutoAdmin.Page.Table)
    @AutoMenu(title = "商城订单", directory = "订单管理")
    public class _ADMIN extends Admin<GoodsOrder, GoodsOrderController> {

        @Post(path = RequestPath.ADMIN)
        @Override
        public Result<PageEntity> findAllToPage(@AutoParam Integer page, @AutoParam(required = false, defaults = "10") Integer size, @AutoParam(required = false) String search, @AutoParam(required = false) List<Filter> filter, @AutoParam(required = false) JemmyJson urlParam, HttpServletRequest request) throws Exception {

            if (ClassUtils.isBlank(filter)) {
                filter = new ArrayList<>();
            }

            filter.add(new Filter("payment_status", 1));

            return super.findAllToPage(page, size, search, filter, urlParam, request);
        }

        @Post(title = "接单", path = RequestPath.ADMIN)
        public Result<?> receiving(@AutoParam String uuid) {
            GoodsOrder order = jpaController.controller.findByUuid(uuid).get();

            if (order.getPaymentStatus() != 1 || (ClassUtils.isExist(order.getTransportStatus()) && !order.getTransportStatus().equals("WAITING_ACCEPT"))) {
                return Result.HTTP400("当前订单状态不可操作");
            }

            if (order.isSharing()) {
                profitSharing(order);
            }

            order.changeTransportStatus("WAITING_SHIPMENTS");
            jpaController.controller.save(order).throwout();

            return Result.HTTP200();
        }

        @Get(title = "订单列表", path = RequestPath.ADMIN)
        public Result<?> findAllByTypeToPage(@AutoParam String type, @AutoParam RequestPage page, @AutoParam(required = false) String search) {
            if (type.equals("TODOS")) {
                var list = goodsOrderMapper.findAllTodosToPage(page.getPage(), page.getPageSize(), search);

                return Result.HTTP200(new PageImpl<>(list, page.getPageable(), goodsOrderMapper.countAllTodos()));
            }

            return Result.HTTP200(new PageImpl<>(goodsOrderMapper.findAllToPage(page.getPage(), page.getPageSize()), page.getPageable(), goodsOrderMapper.countAll()));
        }
    }

    public GoodsOrderController(GoodsOrderMapper goodsOrderMapper,
                                GoodsController goodsController,
                                GoodsSpecificationController goodsSpecificationController,
                                CartController cartController,
                                ImageController imageController,
                                VideoController videoController) {
        super("SO");

        this.goodsOrderMapper = goodsOrderMapper;
        this.goodsController = goodsController;
        this.goodsSpecificationController = goodsSpecificationController;
        this.cartController = cartController;
        this.imageController = imageController;
        this.videoController = videoController;
    }

    @Override
    public String pushMessageContent(GoodsOrder order) {
        StringBuilder message = new StringBuilder();

        if (order.getGoodsItems() != null) {
            for (GoodsItem item : order.getGoodsItems()) {
                message.append("\n")
                        .append("- ")
                        .append(item.getTitle());

                List<JemmyJson> spec = item.getSpecification();

                if (spec != null && !spec.isEmpty()) {
                    message.append(" 【")
                            .append(String.join(", ", spec.stream().map(v -> v.getString("title")).toList()))
                            .append("】");
                }

                message.append(" x")
                        .append(item.getQuantity());
            }
        }

        return message.toString();
    }

    @Override
    public void before(ParamParse param, GoodsOrder order) {
        // 支付类型
        order.setPaymentType(ClassUtils.def(param.getInteger("paymentType", true), 0));

        JemmyArray goodsList = param.getArray("goodsList");
        List<GoodsItem> goodsItems = new ArrayList<>();
        Set<String> goodsUuids = new HashSet<>();
        int price = 0;
        long point = 0L;
        Map<String, Integer> discountMap = new HashMap<>();

        for (int i = 0; i < goodsList.size(); i++) {
            JemmyJson json = goodsList.getJemmyJson(i);
            GoodsItem item = new GoodsItem();

            Goods goods = goodsController.controller.findByUuid(json.get("goods")).get();

            // 判断商品是否可销售
            if (goods.getState() != 1) {
                throw new ResultException(Result.HTTP400("商品已下架"));
            }

            goodsUuids.add(goods.getUuid());
            int quantity = ClassUtils.def(json.get("quantity"), 1);
            List<JemmyJson> specification = new ArrayList<>();
            int specificationPrice = goods.getPrice();
            // 计算规格积分
            long specificationPoints = goods.getPoints();

            if (json.containsKey("specification") && !json.getJemmyArray("specification").isEmpty()) {
                List<GoodsSpecification> specifications = goodsSpecificationController.findAllByUuids(json.getJemmyArray("specification").toJavaList()).get();

                // 按规格种类分组
                Map<String, List<GoodsSpecification>> map = specifications.stream().filter(v -> ClassUtils.isExist(v.getCategory())).collect(Collectors.groupingBy(GoodsSpecification::getCategory));
                // 校验规格种类：一个种类只能选择一次
                for (String key : map.keySet()) {
                    if (map.get(key).size() > 1) {
                        throw new ResultException(Result.HTTP400("A specification type can only be selected once"));
                    }
                }

                for (GoodsSpecification goodsSpecification : specifications) {
                    if (goodsSpecification.getStock() < quantity) {
                        throw new ResultException(Result.of(ResultCode.HTTP203).setCode("COMMODITY_SHORTAGE").setMessage("商品库存不足"));
                    }

                    JemmyJson specJson = new JemmyJson();

                    specJson.put("uuid", goodsSpecification.getUuid());
                    specJson.put("title", goodsSpecification.getTitle());

                    specification.add(specJson);
                    specificationPrice += goodsSpecification.getPrice();
                    specificationPoints += goodsSpecification.getPoints();
                    // 减少对应库存
                    goodsSpecification.setStock(goodsSpecification.getStock() - quantity);
                }
            } else {
                if (goods.getStock() < quantity) {
                    throw new ResultException(Result.of(ResultCode.HTTP203).setCode("COMMODITY_SHORTAGE").setMessage("商品库存不足"));
                }

                goods.setStock(goods.getStock() - quantity);
            }

            item.setGoods(goods);
            item.setCover(goods.getCover());
            item.setTitle(goods.getTitle());
            item.setSpecification(specification);
            item.setPrice(specificationPrice);
            item.setTotalPrice(specificationPrice);
            item.setQuantity(quantity);

            goodsItems.add(item);

            switch (order.getPaymentType()) {
                case 0:
                    // 价格
                    price += item.getTotalPrice() * quantity;
                    break;
                case 1:
                    // 积分
                    point += specificationPoints * quantity;
            }
        }

        switch (order.getPaymentType()) {
            case 1:
                order.setPoint(point);
                break;
        }

        order.setName("商品订单");
        order.setTotalPrice(price);
        order.setGoodsItems(goodsItems);

        // 将商品从购物车移除
        cartController.deleteByGoodsUuids(order.getUser(), goodsUuids.stream().toList());
    }

    @Override
    public void after(GoodsOrder order) {
        super.after(order);

        boolean hasDownloadInfo = true;

        List<GoodsItem> goodsItems = order.getGoodsItems();

        for (GoodsItem item : goodsItems) {
            Goods g = item.getGoods();
            // 增加销量
            g.setSales(g.getSales() + item.getQuantity());

            if (ClassUtils.isBlank(g.getDownloadInfo())) {
                hasDownloadInfo = false;
            }
        }

        if (hasDownloadInfo) {
            order.changeTransportStatus("WAITING_COMMENT");
        }
    }

    @Override
    @Get(title = "查询订单")
    public Result<GoodsOrder> findByUuid(@AutoParam String uuid) {
        return Result.data(goodsOrderMapper.findByUuidAndUserUuid(uuid, UserUtils.getUserId()));
    }

    @Override
    @Get
    public Result<Page<GoodsOrder>> findAllByUserToPage(@AutoParam String type, @AutoParam Integer page, @AutoParam Integer pageSize) {
        String userId = UserUtils.getUserId();
        return Result.HTTP200(new PageImpl<>(goodsOrderMapper.findAllByUserToPage(userId, page, pageSize, type), PageRequest.of(page, pageSize, Sort.Direction.DESC, "createdDate"), goodsOrderMapper.countAllByUser(userId, type)));
    }

    /**
     * 评价
     */
    @Post
    public Result<?> releaseComment(@AutoParam String uuid, @AutoParam JemmyArray comments) {
        User user = UserUtils.getUser(uClass);

        try {
            // 线程锁
            controller.keyLock.lock(this.getClass().getName() + user.getUuid() + "-ReleaseComment");

            GoodsOrder order = repository.findByUuidAndUser(uuid, user);

            if (order == null) {
                return Result.HTTP404();
            }

            // 校验状态，仅支持待评价状态
            if (!order.getTransportStatus().equals("WAITING_COMMENT")) {
                return Result.HTTP400(order.getTransportStatus().equals("SUCCESS") ? "您已评价，无需重复评价" : "当前订单状态不支持评价");
            }

            Map<String, List<GoodsItem>> itemMap = order.getGoodsItems().stream().collect(Collectors.groupingBy(GoodsItem::getUuid));

            // 事务
            controller.transaction.execute(status -> {
                for (int i = 0; i < comments.size(); i++) {
                    JemmyJson item = comments.getJemmyJson(i);

                    GoodsItem goodsItem = itemMap.get(item.getString("itemUuid")).getFirst();

                    Comment comment = new Comment();

                    comment.setSource("GOODS");
                    comment.setIdentifier(goodsItem.getGoods().getUuid());
                    comment.setUser(user);
                    comment.setContent(item.getString("content"));
                    comment.setScore(item.getInteger("score"));

                    List<String> photoUuids = item.getList("photos");

                    if (!photoUuids.isEmpty()) {
                        List<ResourceImage> resourceImages = new ArrayList<>();

                        for (String photoUuid : photoUuids) {
                            resourceImages.add(imageController.controller.findByUuid(photoUuid).get());
                        }

                        comment.setPhotos(resourceImages);
                    }

                    String videoUuid = item.getString("video");

                    if (ClassUtils.isExist(videoUuid)) {
                        comment.setVideo(videoController.controller.findByUuid(videoUuid).get());
                    }

                    comment.save();
                }

                order.changeTransportStatus("SUCCESS");
                order.save();

                return true;
            });

            return Result.HTTP200();
        } catch (InterruptedException e) {
            return Result.<String>HTTP500("Thread lock exception").putMessage(e.getMessage());
        } finally {
            controller.keyLock.unlock(this.getClass().getName() + user.getUuid() + "-ReleaseComment");
        }
    }
}
