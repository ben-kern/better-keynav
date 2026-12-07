package com.dpadwarrior.betterkeynav.shizuku;

interface IDpadKeyService {
    // Shizuku stops a user service by sending transaction code 16777115 (= 16777114 here, since
    // AIDL adds FIRST_CALL_TRANSACTION). Without this exact id Shizuku's destroy call never reaches
    // DpadKeyService.destroy(), so every replaced service process is leaked. Do not change.
    void destroy() = 16777114;

    void sendKeyEvent(int keyCode) = 1;
}
