@ApplicationModule(
        displayName = "Notifications",
        allowedDependencies = {
                "users :: api",
                "users :: events",
                "adminelectoral :: api",
                "adminelectoral :: enums",
                "adminelectoral :: events",
                "shared"})
package com.luisbaquiax.electionsgt.modules.notifications;

import org.springframework.modulith.ApplicationModule;
