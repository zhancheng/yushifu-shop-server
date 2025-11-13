package com.jemmy.framework.component.domain;

import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.request.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;

@AutoAPI
public class DomainController extends JpaController<Domain, DomainRepository> {

    @AutoAdmin
    public static class _ADMIN extends Admin<Domain, DomainController> {}

    public Boolean check(HostAuthority.HostAuthorityEnum authority) {
        HttpServletRequest request = RequestUtils.getServlet();

        String origin = request.getServerName();

        System.out.println(origin);

        if (ClassUtils.isBlank(origin)) {
            return false;
        }

        Domain domain = repository.findByHost(origin);

        if (ClassUtils.isBlank(domain)) {
            return false;
        }

        return domain.getAuthorityList().contains(authority.name());
    }
}
