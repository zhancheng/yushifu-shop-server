package com.jemmy.shop.goods;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.result.Result;
import com.jemmy.shop.cart.CartController;
import com.jemmy.shop.label.Label;
import com.jemmy.shop.specification.GoodsSpecification;
import com.jemmy.shop.specification.GoodsSpecificationController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@AutoAPI
public class GoodsController extends JpaController<Goods, GoodsRepository> {

    private final CartController cartController;

    private final GoodsSpecificationController goodsSpecificationController;

    private final GoodsMapper goodsMapper;

    public GoodsController(CartController cartController, GoodsSpecificationController goodsSpecificationController, GoodsMapper goodsMapper) {
        this.cartController = cartController;
        this.goodsSpecificationController = goodsSpecificationController;
        this.goodsMapper = goodsMapper;
    }

    @AutoAdmin(operating = GoodsTableOperating.class)
    @AutoMenu(title = "商品", directory = {"商城管理", "商品管理"})
    public class _ADMIN extends Admin<Goods, GoodsController> {

        /**
         * 下架
         */
        @Post(path = RequestPath.ADMIN)
        public Result<?> outShelf(@AutoParam Goods goods) {
            // 改变状态
            goods.setState(2);
            // 购物车失效
            cartController.failure(goods);
            // 保存
            return jpaController.controller.save(goods);
        }

        /**
         * 上架
         */
        @Post(path = RequestPath.ADMIN)
        public Result<?> hitShelf(@AutoParam Goods goods) {
            // 改变状态
            goods.setState(1);
            // 保存
            return jpaController.controller.save(goods);
        }

        @Override
        @Transactional
        public Result<String> save(@AutoParam Goods entity) {
            // 购物车失效
            cartController.failure(entity);

            if (!ClassUtils.isBlank(entity.getUuid())) {
                Goods o = controller.findByUuid(entity.getUuid()).get();

                List<GoodsSpecification> osp = o.getSpecifications();
                List<GoodsSpecification> sp = entity.getSpecifications();
                List<GoodsSpecification> change = new ArrayList<>();

                if (ClassUtils.isExist(sp)) {
                    for (GoodsSpecification s : sp) {
                        if (ClassUtils.isExist(s.getUuid())) {
                            for (int i = 0; i < osp.size(); i++) {
                                GoodsSpecification os = osp.get(i);
                                if (os.getUuid().equals(s.getUuid())) {
                                    if (!os.getTitle().equals(s.getTitle()) || !os.getCategory().equals(s.getCategory())) {
                                        change.add(os);
                                    }
                                    osp.remove(i);
                                    break;
                                }
                            }
                        }
                    }
                }

                if (!osp.isEmpty()) {
                    goodsSpecificationController.deleteByUuids(osp);
                }
            }

            // 保存
            return super.save(entity);
        }
    }

    @Get
    public Result<Goods> findByUuid(@AutoParam String uuid) {
        return controller.findByUuid(uuid);
    }

    /**
     * 根据标签查找商品 - 分页
     */
    @Get
    public Result<?> findByLabelToPage(@AutoParam Label label, @AutoParam(required = false, defaults = "0") Integer page, @AutoParam(required = false, defaults = "10") Integer size) {
        List<String> labels = new ArrayList<>();
        labels.add(label.getUuid());
        List<Goods> goods = goodsMapper.findAllByLabelsInToPage(labels, page, size);
        return Result.HTTP200(new PageImpl<>(goods, PageRequest.of(page, size, Sort.Direction.DESC, "createdDate"), goodsMapper.countAllByLabelsInToPage(labels)));
    }

    /**
     * 根据分类查找所有商品 - 分页
     */
    @Get
    public Result<?> findAllByCategory(@AutoParam(required = false) String category, @AutoParam(required = false, defaults = "0") Integer page, @AutoParam(required = false, defaults = "10") Integer size, @AutoParam(required = false) String search) {
        return Result.HTTP200(new PageImpl<>(goodsMapper.findAllToPage(page, size, category, search), PageRequest.of(page, size, Sort.Direction.DESC, "createdDate"), goodsMapper.countAllToPage(category, search)));
    }

    /**
     * 模糊查找商品名称 - 分页
     */
    @Get
    public Result<Page<Goods>> findAllByTitleLike(@AutoParam String title, @AutoParam(required = false, defaults = "0") Integer page, @AutoParam(required = false, defaults = "10") Integer size) {
        return Result.HTTP200(repository.findAllByTitleLike(title, PageRequest.of(page, size, Sort.Direction.DESC, "createdDate")));
    }

    @Get(title = "获取 10 个积分商品")
    public Result<List<Goods>> findPortionToPoints() {
        return Result.HTTP200(goodsMapper.findPortionToPoints());
    }

    @Get(title = "获取商品规格")
    public Result<List<GoodsSpecification>> findAllSpecificationByUuid(@AutoParam String uuid) {
        return Result.HTTP200(repository.findAllSpecificationByUuid(uuid));
    }

}
