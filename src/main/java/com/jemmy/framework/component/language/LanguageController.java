package com.jemmy.framework.component.language;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.controller.ControllerAttr;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.LockMap;
import com.jemmy.framework.utils.result.Result;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 语言包 2.0
 *
 * 后台兼容 1.0 版本，通过修改 LanguageConfig 接口中的 LATEST 属性进行修改
 *
 * LATEST = true = 2.0
 * LATEST = false = 1.0
 *
 * */

@AutoAPI
@ControllerAttr
public class LanguageController extends JpaController<Language, LanguageRepository> {

    private final LockMap<String> keyLock = LockMap.forLargeKeySet();

    // 缓存语言包
    private final Map<String, Language> cache = new HashMap<>();

    @AutoAdmin
    public class _ADMIN extends Admin<Language, LanguageController> {

        @Override
        @Post(path = RequestPath.ADMIN)
        public Result<String> save(@AutoParam Language language) {

            try {
                JemmyJson.toJemmyJson(language.getData());
            } catch (Exception e) {
                return Result.HTTP400("数据结构必须为 JSON 格式");
            }

            if (language.isDefault()) {
                restoreDefault();
            }

            super.save(language).throwout();

            // 缓存更新后的语言包
            cache.put(language.getUuid(), language);

            return Result.data(language.getUuid());
        }

        @Override
        public void beforeChangeField(Language entity, String field, Object value) {
            if (field.equals("isDefault") && value instanceof Boolean && (Boolean) value) {
                restoreDefault();
            }
        }

        @Override
        public void afterChangeField(Language entity, String field, Object value) {
            // 缓存更新后的语言包
            cache.put(entity.getUuid(), entity);
        }
    }

    @Get
    public Result<Language> findLanguageByUuid(@AutoParam(required = false) String uuid) {
        if (ClassUtils.isBlank(uuid)) {
            // 查找默认语言包
            for (String key : cache.keySet()) {
                if (cache.get(key).isDefault()) {
                    return Result.data(cache.get(key));
                }
            }
        }

        if (cache.containsKey(uuid)) {
            return Result.data(cache.get(uuid));
        }

        Language language = repository.findByUuid(uuid);

        if (language == null) {
            return Result.HTTP200();
        } else {
            // 缓存
            cache.put(uuid, language);
        }

        return Result.HTTP200(language);
    }

    @Get(title = "查询所有信息")
    public Result<List<Map<String, Object>>> findAllInfo() {
        return Result.data(repository.findAllInfo());
    }

    /**
     * 更新语言包
     * @param data Json 数据
     */
    @Post
    public Result<?> updateLanguage(@AutoParam JemmyJson data) {
        List<Language> languages = repository.findAll();

        if (!languages.isEmpty()) {
            for (Language language : languages) {
                JemmyJson json = JemmyJson.toJemmyJson(language.getData());

                data.forEach((k, v) -> {
                    if (!json.containsKey(k)) {
                        json.put(k, v);
                    }
                });

                language.setData(json.toJSONString());
            }

            // 保存
            repository.saveAll(languages);
        }

        return Result.HTTP200();
    }

    private void restoreDefault() {
        if (controller.criteria.count((spec, cb) -> spec.addPredicate(root -> cb.equal(root.get("isDefault"), true))) > 0) {
            controller.criteria.update(((cr, root, cb) -> {
                cr.where(cb.equal(root.get("isDefault"), true));
                cr.set(root.get("isDefault"), false);
            }));

            cache.forEach((k, v) -> {
                if (v.isDefault()) {
                    v.setDefault(false);
                }
            });
        }
    }
}
