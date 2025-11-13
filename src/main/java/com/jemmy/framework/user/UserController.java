package com.jemmy.framework.user;

import com.jemmy.framework.auto.api.annotation.AutoAPI;

@AutoAPI
public class UserController extends com.jemmy.framework.component.user.UserController<User, UserRepository> {

    public UserController() {
        super("GU");
    }
}
