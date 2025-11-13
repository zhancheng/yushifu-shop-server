package com.jemmy.framework.component.user.authorization;

import com.jemmy.framework.controller.JpaController;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthorizationController extends JpaController<Authorization, AuthorizationRepository> {

    public Authorization getAuthorization(String entity, String name, String value) {
        return repository.findByEntityAndNameAndValue(entity, name, value);
    }

}
