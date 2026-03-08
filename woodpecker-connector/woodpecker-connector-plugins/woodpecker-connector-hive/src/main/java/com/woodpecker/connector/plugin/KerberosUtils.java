package com.woodpecker.connector.plugin;

import com.woodpecker.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.security.UserGroupInformation;
import org.apache.kerby.kerberos.kerb.keytab.Keytab;
import org.apache.kerby.kerberos.kerb.type.base.PrincipalName;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Slf4j
public class KerberosUtils {

    public static final String JAVA_SECURITY_KRB5_CONF = "java.security.krb5.conf";
    public static final String HADOOP_SECURITY_AUTHENTICATION = "hadoop.security.authentication";
    public static final String KERBEROS = "kerberos";

    public static boolean checkKerberosConfig(String keytabPrincipal, String keytabPath, String krb5Config){
        if(StringUtils.isEmptyOrNullStr(keytabPrincipal)){
            return false;
        }
        if(StringUtils.isEmptyOrNullStr(keytabPath)){
            return false;
        }
        if(StringUtils.isEmptyOrNullStr(krb5Config)){
            return false;
        }
        return true;
    }

    public static List<String> getPrincipalListFromKeytab(String keytabPath) throws IOException {
        Keytab keytab = Keytab.loadKeytab(new File(keytabPath));
        List<PrincipalName> principalNameList = keytab.getPrincipals();
        List<String> principalList = new ArrayList<>();
        for (PrincipalName principalName : principalNameList) {
            log.info("from keytab: {}, find principalName: {}", keytabPath, principalName);
            principalList.add(principalName.getName());
        }
        return principalList;
    }

    public static boolean initKerberos(String keytabPrincipal, String keytabPath, String krb5Config){
        boolean kerberosInit = false;
        try {
            Configuration conf = new Configuration();
            System.setProperty(JAVA_SECURITY_KRB5_CONF, krb5Config);
            conf.set(HADOOP_SECURITY_AUTHENTICATION, KERBEROS);
            UserGroupInformation.setConfiguration(conf);
            UserGroupInformation.loginUserFromKeytab(keytabPrincipal, keytabPath);
            kerberosInit = true;
        } catch (IOException e) {
            log.error("initKerberos error", e);
        }
        return kerberosInit;
    }
}
