package com.airline.dao;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
final class Passwords {
 private static final int ITERATIONS=600000;
 private static byte[] derive(String p, byte[] salt, int rounds) {
  PBEKeySpec spec=new PBEKeySpec(p.toCharArray(),salt,rounds,256);
  try {return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
  catch(GeneralSecurityException e){throw new IllegalStateException(e);}
  finally {spec.clearPassword();}
 }
 static String hash(String p) {
  byte[] salt=new byte[16]; new SecureRandom().nextBytes(salt);
  return ITERATIONS+":"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(p,salt,ITERATIONS));
 }
 static boolean verify(String p,String encoded) {
  try {String[] s=encoded.split(":"); int rounds=Integer.parseInt(s[0]);
   return rounds==ITERATIONS && MessageDigest.isEqual(Base64.getDecoder().decode(s[2]),derive(p,Base64.getDecoder().decode(s[1]),rounds));
  } catch(RuntimeException ex){return false;}
 }
}
