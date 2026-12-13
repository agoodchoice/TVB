package com.etnet.utilities;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/**
 * Basic symmetric encryption Copy from Basic symmetric encryption example inside
 * http://www.java2s.com/Code/Java/Security/Basicsymmetricencryptionexample.htm
 */
public class EncryptKeyUtil {

    // Key length must be 128/192/256 bits.
    // private static byte[] keyBytes = new byte[] {
    // 0x01, 0x00, 0x03, 0x02, 0x05, 0x04, 0x07, 0x06, 0x09, 0x08,
    // 0x17, 0x16, 0x0c, 0x0e, 0x0d, 0x0f };
    private static byte[] keyBytes = new byte[] { 0x13, 0x11, 0x05, 0x26, 0x0b, 0x6c, 0x02, 0x0e, 0x11, 0x0b, 0x18,
            0x0c, 0x00, 0x0a, 0x7b, 0x09 };

    private static SecretKey aesKey = new SecretKeySpec(keyBytes, "AES");

    private static Cipher cipher = null;
    private static byte[] input = null;
    private static byte[] plainText = null;
    private static byte[] cipherText = null;

    public EncryptKeyUtil() {

    }

    // encryption pass
    public static String encryptText(String paintText) {

        // System.out.println("input text : " + paintText);
        input = paintText.getBytes();

        // String strEncode =
        // com.etnet.utilities.Base64.encodeString(paintText);
        // logonKey = com.etnet.utilities.Base64.decodeToString(strEncode);
        // input = strEncode.getBytes();

        // System.out.println("input encode text : " + new String(input));

        try {
            // KeyGenerator keygen = KeyGenerator.getInstance("AES");
            // keygen.init(128); //this works fine!
            // keygen.init(256); //this breaks!
            // aesKey = keygen.generateKey();

            cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");

            cipher.init(Cipher.ENCRYPT_MODE, aesKey);
            cipherText = cipher.doFinal(input);

        } catch (InvalidKeyException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (BadPaddingException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        }
        // System.out.println("Encrypt cipher text: " + toHex(cipherText));
        return toHex(cipherText);
    }

    // decryption pass
    // public static String decryptText(byte[] cipherText) {
    public static String decryptText(String inCipherText) {

        // System.out.println("input cipherText : " + inCipherText);
        cipherText = fromHex(inCipherText);

        try {
            // KeyGenerator keygen = KeyGenerator.getInstance("AES");
            // keygen.init(128); //this works fine!
            // keygen.init(256); //this breaks!
            // aesKey = keygen.generateKey();

            cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");

            cipher.init(Cipher.DECRYPT_MODE, aesKey);
            plainText = cipher.doFinal(cipherText);

            // String strEncode =
            // com.etnet.utilities.Base64.encodeString(paintText);

        } catch (InvalidKeyException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (BadPaddingException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        }

        // System.out.println("Decrypt Encoded text : " + new
        // String(plainText));

        // String clearText = com.etnet.utilities.Base64.decodeToString(new
        // String(plainText));
        // System.out.println("Decrypt plain text : " + clearText);

        // System.out.println("Decrypt plain text : " + new String(plainText));

        return new String(plainText);
        // return clearText;

    }

    // public static String getHexString(byte[] b) throws Exception {
    // String result = "";
    // for (int i = 0; i < b.length; i++) {
    // result +=
    // Integer.toString((b[i] & 0xff) + 0x100, 16).substring(1);
    // }
    // return result;
    // }
    private static String toHex(byte[] ba) {
        StringBuffer sb = new StringBuffer("");
        for (int i = 0; i < ba.length; i++) {
            sb.append(Integer.toHexString((ba[i] >> 4) & 0x0F));
            sb.append(Integer.toHexString(ba[i] & 0x0F));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String s) {
        int n = s.length() / 2;
        byte[] res = new byte[n];
        for (int i = 0; i < n; i++) {
            res[i] = (byte) (Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16));
        }
        return res;
    }

    public static void main(String[] args) {
        // String enc = EncryptKeyUtil.encryptText("iquser:iq123");
        String enc = EncryptKeyUtil.encryptText(":");
        EncryptKeyUtil.decryptText(enc);
        // EncryptKeyUtil.decryptText("0871363c4e209e51c914088d5f41bab7");
    }

}

// 16 length x8 =128, 24 length x8 =192, 32 length x8 =256
// private static byte[] keyBytes = new byte[] { //16: give error:
// javax.crypto.IllegalBlockSizeException: data not
// block size aligned
// 0x01, 0x00, 0x03, 0x02, 0x05, 0x04, 0x07, 0x06, 0x09, 0x08,
// 0x17, 0x16, 0x0c, 0x0d, 0x0e, 0x0f };
//
// private static byte[] keyBytes = new byte[] { //24: give err:
// java.security.InvalidKeyException: Illegal key size or
// default parameters
// 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09,
// 0x0a, 0x0b, 0x0c, 0x0d, 0x0e, 0x0f, 0x10, 0x11, 0x12, 0x13,
// 0x14, 0x15, 0x16, 0x17 };
//
// private static byte[] keyBytes = new byte[] { //32: give err:
// java.security.InvalidKeyException: Illegal key size or
// default parameters
// 0x01, 0x00, 0x03, 0x02, 0x05, 0x04, 0x07, 0x06, 0x09, 0x08,
// 0x17, 0x16, 0x0c, 0x0d, 0x0e, 0x0f, 0x10, 0x11, 0x12, 0x13,
// 0x01, 0x00, 0x03, 0x02, 0x05, 0x04, 0x07, 0x06, 0x09, 0x08,
// 0x14, 0x15 };
// //encryption pass
// public static String encryptText(String paintText) {
// Security.addProvider(new
// org.bouncycastle.jce.provider.BouncyCastleProvider());
// //key = new SecretKeySpec(keyBytes, "AES");
// IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
//
//
// input = paintText.getBytes();
// System.out.println("input text : " + new String(input));
// cipherText = new byte[input.length];
//
// try {
// //KeyGenerator keygen = KeyGenerator.getInstance("AES"); //
// // keygen.init(128); //this works fine!
// //keygen.init(128); //this breaks!
// //key = keygen.generateKey();
//
// cipher = Cipher.getInstance("AES/ECB/NoPadding", "BC");
// cipher.init(Cipher.ENCRYPT_MODE, key);
//
// //cipher.init(Cipher.ENCRYPT_MODE,key,ivSpec,sr);
// //cipher.init(Cipher.ENCRYPT_MODE,key,ivSpec);
//
// ctLength = cipher.update(input, 0, input.length, cipherText, 0);
// ctLength += cipher.doFinal(cipherText, ctLength);
// } catch (InvalidKeyException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (ShortBufferException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (IllegalBlockSizeException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (BadPaddingException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (NoSuchAlgorithmException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (NoSuchProviderException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (NoSuchPaddingException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// // } catch (InvalidAlgorithmParameterException e) {
// // // XXX Auto-generated catch block
// // e.printStackTrace();
// }
// System.out.println("cipher text: " + new String(cipherText) + " bytes: " +
// ctLength);
// return new String(cipherText);
// }
//
// // decryption pass
// public static String decryptText(String cipherText) {
// Security.addProvider(new
// org.bouncycastle.jce.provider.BouncyCastleProvider());
// //key = new SecretKeySpec(keyBytes, "AES");
//
// input = cipherText.getBytes();
// System.out.println("input cipherText : " + new String(input));
// //ctLength = cipher.getOutputSize(cipherText.length);
// ctLength = input.length;
// plainText = new byte[ctLength];
// System.out.println("cipherText bytes length: " + ctLength);
//
// try {
// // KeyGenerator keygen = KeyGenerator.getInstance("AES"); //
// // keygen.init(128); //this works fine!
// // //keygen.init(256); //this breaks!
// // SecretKey key = keygen.generateKey();
//
// cipher = Cipher.getInstance("AES/ECB/NoPadding", "BC");
// cipher.init(Cipher.DECRYPT_MODE, key);
// ptLength = cipher.update(input, 0, ctLength, plainText, 0);
// ptLength += cipher.doFinal(plainText, ptLength);
//
// } catch (InvalidKeyException e) {
// // XXX Auto-generated catch block
// //e.printStackTrace();
// } catch (ShortBufferException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (IllegalBlockSizeException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (BadPaddingException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (NoSuchAlgorithmException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (NoSuchProviderException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// } catch (NoSuchPaddingException e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// }
// System.out.println("plain text : " + new String(plainText) + " bytes: " +
// ptLength);
//
// try {
// System.out.println("plain : "+getHexString(plainText));
// } catch (Exception e) {
// // XXX Auto-generated catch block
// e.printStackTrace();
// }
// return new String(plainText);
//
//
// }
