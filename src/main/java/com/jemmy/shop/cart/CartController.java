package com.jemmy.shop.cart;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.auto.param.AutoParamType;
import com.jemmy.framework.exception.ResultException;
import com.jemmy.framework.user.User;
import com.jemmy.framework.component.user.UserUtils;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.shop.goods.Goods;
import com.jemmy.shop.specification.GoodsSpecification;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AutoAPI
public class CartController extends JpaController<Cart, CartRepository> {

    /**
     * 添加商品至购物车
     */
    @Post
    public Result<?> add(@AutoParam(type = AutoParamType.ID_TO_ENTITY) Goods goods, @AutoParam(required = false) List<GoodsSpecification> specifications, @AutoParam(required = false, defaults = "1") Integer quantity) {

        // 商品是否可用状态
        if (!goods.getStatus().equals(1)) {
            return Result.HTTP400("The item has expired and cannot be added to the cart");
        }

        Cart cart;

        if (specifications != null) {
            // 规格是否属于当前商品
            for (GoodsSpecification specification : specifications) {
                if (goods.getSpecifications().stream().noneMatch((v) ->  v.getUuid().equals(specification.getUuid()))) {
                    return Result.HTTP400("Specifications do not belong to the current product");
                }
            }

            // 获取购物车数据，判断是否已存在对应规格的商品
            cart = repository.findByUserAndGoodsAndStateAndSpecificationsIsIn(UserUtils.getUser(), goods, 1, specifications);
        } else {
            cart = repository.findByUserAndGoods(UserUtils.getUser(), goods);
        }

        if (cart == null) {
            cart = new Cart();
            cart.setUser(UserUtils.getUser(User.class));
            cart.setGoods(goods);
            cart.setSpecifications(specifications);
            cart.setQuantity(quantity);
        } else {
            // 如已存在，更新数量即可
            cart.setQuantity(cart.getQuantity() + quantity);
        }

        // 检验库存
        if (specifications != null) {
            for (GoodsSpecification specification : specifications) {
                if (specification.getStock() < cart.getQuantity()) {
                    return Result.HTTP203("库存不足");
                }
            }
        } else if (goods.getStock() < quantity) {
            return Result.HTTP203("库存不足");
        }

        return controller.save(cart);
    }

    @Post(title = "更新购物车")
    public Result<?> update(@AutoParam String cart, @AutoParam List<GoodsSpecification> specifications, @AutoParam(required = false, defaults = "1") Integer quantity) {
        Cart c = repository.findByUuidAndUser(cart, UserUtils.getUser());

        if (ClassUtils.isBlank(c)) {
            return Result.HTTP404();
        }

        Goods goods = c.getGoods();

        // 校验
        checkSpecifications(goods, specifications, quantity);

        c.setSpecifications(specifications);
        c.setQuantity(quantity);

        return controller.save(c);
    }

    /**
     * 删除购物车
     * @param uuid 购物车 UUID
     */
    @Post
    public Result<?> delete(@AutoParam String uuid) {
        repository.deleteByUserAndUuid(UserUtils.getUser(), uuid);
        return Result.HTTP200();
    }

    /**
     * 查询是否已加入购物车
     */
    @Get
    public Result<Boolean> isAdded(@AutoParam Goods goods, @AutoParam List<GoodsSpecification> specifications) {
        return Result.HTTP200(repository.existsByGoodsAndStateAndSpecificationsIsIn(goods, 1, specifications));
    }

    @Get
    public Result<List<Cart>> findAll() {
        return Result.HTTP200(repository.findAllByUser(UserUtils.getUser()));
    }

    @Get
    public Result<Map<String, Map<String, Integer>>> findQuantityByUser() {
        List<Object[]> res = repository.findUuidAndQuantityByUser(UserUtils.getUser());

        Map<String, Map<String, Integer>> map = new HashMap<>();

        for (Object[] item : res) {
            if (map.containsKey((String) item[0])) {
                Map<String, Integer> v = map.get((String) item[0]);
                v.put("t", v.get("t") + (Integer) item[1]);
                v.put("i", v.get("i") + 1);
            } else {
                map.put((String) item[0], new HashMap<>() {
                    {
                        put("t", (Integer) item[1]);
                        put("i", 1);
                    }
                });
            }
        }

        return Result.HTTP200(map);
    }

    /**
     * 设置购物车选中记录
     */
    @Post
    public Result<?> setSelectedByUuid(@AutoParam String uuid, @AutoParam Boolean selected) {
        repository.updateSelectedByUuidAndUser(selected, uuid, UserUtils.getUser());
        return Result.HTTP200();
    }

    /**
     * 写入购物车数量
     */
    @Post
    public Result<?> setQuantityByUuid(@AutoParam String uuid, @AutoParam Integer quantity) {
        Cart cart = repository.findByUuidAndUser(uuid, UserUtils.getUser());
        // 数据不存在
        if (cart == null) {
            return Result.HTTP404();
        }
        // 校验库存
        for (GoodsSpecification specification : cart.getSpecifications()) {
            if (specification.getStock() < quantity) {
                return Result.HTTP203("inventory shortage").setCode("INVENTORY_SHORTAGE");
            }
        }
        // 写入库存
        cart.setQuantity(quantity);
        // 返回状态码
        return controller.save(cart).toEmpty();
    }

    @Get
    public Result<Integer> countQuantity() {
        return Result.HTTP200(repository.countByUser(UserUtils.getUser()));
    }

    /**
     * 删除购物车
     */
    public void deleteByGoodsUuids(User user, List<String> uuids) {
        repository.deleteByUserAndGoodsUuidIn(user, uuids);
    }

    /**
     * 根据商品判断是否将购物车失效
     * @param goods 商品
     */
    public void failure(Goods goods) {
        if (ClassUtils.isBlank(goods.getUuid())) {
            return;
        }

        // 设置失效的购物车
        repository.updateFailureByGoods(goods);
    }

    private void checkSpecifications(Goods goods, List<GoodsSpecification> specifications, Integer quantity) {
        if (ClassUtils.isBlank(goods)) {
            throw new ResultException(Result.HTTP404());
        }

        // 商品是否可用状态
        if (!goods.getStatus().equals(1)) {
            throw new ResultException(Result.HTTP400("The item has expired and cannot be added to the cart"));
        }

        // 规格是否属于当前商品
        for (GoodsSpecification specification : specifications) {
            if (goods.getSpecifications().stream().noneMatch((v) ->  v.getUuid().equals(specification.getUuid()))) {
                throw new ResultException(Result.HTTP400("Specifications do not belong to the current product"));
            }
        }

        // 检验库存
        for (GoodsSpecification specification : specifications) {
            if (specification.getStock() < quantity) {
                throw new ResultException(Result.HTTP400("Commodity shortage", "COMMODITY_SHORTAGE"));
            }
        }
    }
}