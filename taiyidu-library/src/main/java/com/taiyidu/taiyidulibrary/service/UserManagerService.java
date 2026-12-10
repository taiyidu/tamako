package com.taiyidu.taiyidulibrary.service;

import com.taiyidu.taiyidulibrary.domain.dto.*;

public interface UserManagerService {
    LoginRespDto login(LoginDTO loginDTO);

    SysUserDto getUserInfo();

    void register(RegisterDTO registerDTO);

    void favorites(SaveFavoritesDoc saveFavoritesDoc);

    void unfavorites(SaveFavoritesDoc saveFavoritesDoc);
}
