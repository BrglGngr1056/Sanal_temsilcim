package com.sanaltemsilcim.gorev3_interaction.common;

/**
 * İş kuralı ihlali: istek biçimsel olarak geçerlidir ama bir iş kuralı gereği reddedilir
 * (ör. kontenjan dolu, öğrenci derse kayıtlı değil, geçersiz durum geçişi).
 * GlobalExceptionHandler bunu HTTP 422 ve {"code": "..."} ile döndürür.
 * BadRequestException'ı genişlettiği için eski testlerdeki assertThrows(BadRequestException.class) de geçer.
 */
public class BusinessRuleException extends BadRequestException {

    private final String code;

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
