package com.luisbaquiax.electionsgt.modules.users.application.port.out;

public interface IPasswordHasher {

    String hash(String contrasena);

    boolean coincide(String contrasena, String hash);
}
