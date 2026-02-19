package fr.pd2s.backend.config;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Provides Hub R's RSA private key bean for decryption of AES keys. */
@Configuration
public class DecryptConfig {

  private final String privateKeyBase64 =
      "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCOY54xsD41pmSKHaQmPV3UAge73bU/ifgMlYRJj5u4"
          + "sVYGMldZ2kFGqG03U0vBQJS6c8HEskST0dGdslzFYMFZAXyraxX7K2dnTFRi0wFNewNGG9IXgyc0ngcsw0RbpKYfv62f1"
          + "zDVs9+W8WxsecRnkP5IeuWcTTfEpdgSj8nUePz0tu7hMzVXmXtZNwQWHnCXqOE8cCrSfvT/hlnBXLNv/JXSDlBa7PB1N4"
          + "Lzo8ixQ45Vzm0r6e8aVPrczCNLYieRB0rn/OW29uIwnwdsWxjvdPbnjlp84/e9UgkdmKLlYdFdTHeSPcegvXZpSj7aB5J"
          + "AkM5I297gEfUdCFEVv47LAgMBAAECggEAEeyka2jeS+6oVWKp2U58U0X2J0YfnOIHYb4oqwHy/msEgz8vE9aPxQ9KwF4x"
          + "+R/iGR6dU9+FFn6hPpLHbulhLY0sXn/agoXSPIS1UsNxNIm5vceeyOrvsoX6LT5fipHNf82nU6nJMf20tdGqbnVdrhPoj"
          + "sM5yFVIIe8mph+HrsFkMxdm2PpXH63gQP/RQH/BldRexouNhWAmMpE6jcURfn4rDNfsriNRrQ757BofGhnpn3iR1qSFh0"
          + "lZQIbWC4NW7uWud4qInPNeVRCAGbxXJNQnMV16/Zy4awVL7OP6wb6VF2pPralaeTkXeY/HlMcAAMdDu0XJvNvKb0SJkdh"
          + "AIQKBgQDCPipqA2zJ+pSmHd95Ec3CisAb8/BnR5sk5YcO1CoMva+SVu5Mlz2BE8nxE7xHWuD12d61w48goPCl255MzlCu"
          + "tnxNtqH+r1Oz78Q1FzgmuEIch0uOTcJFLuhYHqJaBP/VNbf5SrjcYFFuB97FACmsDu/58qjYNd26rp5oVNtaaQKBgQC7q"
          + "PhR9v8zoeAId3n6l42+sg3NUprR+U5Sd/mMXpgkoY4ROh4LJc2aMNB2yGHKEMihwBKtkH8rMt0lt+H7Z127EKQE6ZT8hN"
          + "Bx8rHTUXYUf7UONim2zSWbOsOWfYGvCWzht4Riua3AKehRh5w4XB0tQpfwXxbB0dA1Xx3b5SPxEwKBgQCQ2BZ8s00eWFM"
          + "chE4uU85hcWHL9l2gRk80dkv+DMvGcHRJ5bURO/5LEFyX/qV5eBUkf3CJjehe5mRM6bXjhD256q5KrROjfU4ncXWYOVZP"
          + "2TrDV0hKN0XUnSP5Ae8CvZOgg8xKgyPSgah3Kjs+H97zRLhCZGbvw0syeB/7oLtpcQKBgBADIu0bfjsRnOQcDbRsKhQTb"
          + "UoPulYgR6aRxiFMEP9PKagepWGeICT/9UmtX2q2c+gZU36rza4J8QS+4/FnqH/Fs7kXlTbWvlJ6uuGlGcY1/2TvCjAm4Q"
          + "aVxQqaOu6Mh1XbKtihr0muSbxrLdFBStwJyp0f//kZxgJH02xn6OExAoGBAIi+Vqi/ZHATymyVxjJVCDr97VyEC41oMZG"
          + "OXMjz+7YYbOmyeyCzrsHyX26MjnVn+w+V+gk9QhiSAqdBB8WKUqV8CGMHay61Zy113cFFfCxoKGOwElUGC35Z6DAQs9Qt"
          + "spIrpUVw1TaRYkNrbAqf3qttNt+HaUNM2Ww4woCbWYqa";

  @Bean
  public PrivateKey privateKey() throws Exception {
    byte[] keyBytes = Base64.getDecoder().decode(privateKeyBase64);
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
    return KeyFactory.getInstance("RSA").generatePrivate(spec);
  }
}
