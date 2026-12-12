package com.woodpecker.connector.plugin;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.woodpecker.common.CommonConstants;
import com.woodpecker.common.param.form.ParamsOptions;
import com.woodpecker.common.param.form.PluginParams;
import com.woodpecker.common.param.form.type.InputParam;
import com.woodpecker.common.param.form.type.SelectParam;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class HiveConfigBuilder extends JdbcConfigBuilder {

    /** 认证方式字段名 */
    private static final String AUTH_TYPE = "auth_type";

    /** 认证方式取值：Kerberos（默认无认证 none） */
    private static final String AUTH_KERBEROS = "kerberos";

    @Override
    public String build(boolean isEn) {
        List<PluginParams> params = new ArrayList<>();
        params.add(getHostInput(isEn));
        params.add(getPortInput(isEn));
        if (getCatalogInput(isEn) != null) {
            params.add(getCatalogInput(isEn));
        }

        params.add(getDatabaseInput(isEn));

        if (getSchemaInput(isEn) != null) {
            params.add(getSchemaInput(isEn));
        }

        params.add(getUserInput(isEn));
        params.add(getPasswordInput(isEn));

        // 认证方式可选，默认无认证；选择 Kerberos 后才展示 keytab 三件套
        params.add(getAuthTypeInput(isEn));
        params.add(getKeytabFile(isEn));
        params.add(getKeytabPrincipal(isEn));
        params.add(getKrb5Conf(isEn));

        params.add(getPropertiesInput(isEn));

        params.addAll(getOtherParams(isEn));

        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        String result = null;

        try {
            result = mapper.writeValueAsString(params);
        } catch (JsonProcessingException e) {
            log.error("json parse error : ", e);
        }
        return result;
    }

    @Override
    protected InputParam getPropertiesInput(boolean isEn) {
        return getInputParam("properties",
                isEn ? "properties" : "参数",
                isEn ? "please enter properties,like key=value;key1=value1" : "请填入参数，格式为key=value;key1=value1", 2, null,
                "hive.resultset.use.unique.column.names=false");
    }

    private SelectParam getAuthTypeInput(boolean isEn) {
        return SelectParam.newBuilder(AUTH_TYPE, isEn ? "Auth Type" : "认证方式")
                .addParamsOptions(new ParamsOptions(isEn ? "None" : "无", "none", false))
                .addParamsOptions(new ParamsOptions("Kerberos", AUTH_KERBEROS, false))
                .setValue("none")
                .setPlaceHolder(isEn ? "please select auth type" : "请选择认证方式")
                .setSize(CommonConstants.SMALL)
                .build();
    }

    /**
     * 标记为仅 Kerberos 认证时展示
     */
    private InputParam kerberosOnly(InputParam param) {
        Map<String, String> showWhen = new HashMap<>();
        showWhen.put("field", AUTH_TYPE);
        showWhen.put("value", AUTH_KERBEROS);
        param.setShowWhen(Collections.unmodifiableMap(showWhen));
        return param;
    }

    private InputParam getKeytabFile(boolean isEn) {
        return kerberosOnly(getInputParam("keytab_file",
                isEn ? "keytab File Path" : "keytab 文件地址",
                isEn ? "please enter keytab File Path" : "请填入 keytab 文件地址", 1,
                null,
                null));
    }

    private InputParam getKeytabPrincipal(boolean isEn) {
        return kerberosOnly(getInputParam("keytab_principal",
                "keytab Principal",
                isEn ? "please enter keytab Principal" : "请填入 keytab 文件对应的 Principal", 1,
                null,
                null));
    }

    private InputParam getKrb5Conf(boolean isEn) {
        return kerberosOnly(getInputParam("krb5_conf",
                isEn ? "krb5.conf File Path" : "krb5.conf 文件地址",
                isEn ? "please enter krb5.conf File Path" : "请填入 krb5.conf 文件地址", 1,
                null,
                null));
    }

}
