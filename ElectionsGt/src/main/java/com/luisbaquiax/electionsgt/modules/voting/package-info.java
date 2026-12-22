@ApplicationModule(
        displayName = "Voting",
        allowedDependencies = {
                "adminelectoral :: api",
                "adminelectoral :: enums",
                "adminelectoral :: events",
                "renap :: api",
                "shared"})
package com.luisbaquiax.electionsgt.modules.voting;

import org.springframework.modulith.ApplicationModule;
