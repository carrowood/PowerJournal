package com.cybertivity.powerjournal;
import java.io.*;
import java.security.*;
import java.security.spec.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: EncryptionLib.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created January 16, 2002
 * @version 1.0
 */

public class EncryptionLib {

	static byte[] salt = {(byte) 0xd4, (byte) 0xa3, (byte) 0xff, (byte) 0x9e,
			(byte) 0x12, (byte) 0xc7, (byte) 0xd0, (byte) 0x84};


	public static byte[] encrypt(String clearText, String password){
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try{
			Cipher c;
			PBEParameterSpec paramSpec;
			SecretKey passwordKey;

			paramSpec = new PBEParameterSpec(salt, 20);
			PBEKeySpec keySpec = new PBEKeySpec(password.toCharArray());
			SecretKeyFactory kf = SecretKeyFactory.getInstance("PBEWithMD5AndDES");
			passwordKey = kf.generateSecret(keySpec);
			c = Cipher.getInstance("PBEWithMD5AndDES");

			c.init(Cipher.ENCRYPT_MODE, passwordKey, paramSpec);

			ObjectOutputStream out = new ObjectOutputStream(baos);
			out.writeObject(new SealedObject(clearText, c));
			out.flush();
		}catch(Exception e){

		}
		return baos.toByteArray();
	}


	public static String decrypt(byte[] cipherText, String password){
		String clearText = "";
		try{
			Cipher c;
			PBEParameterSpec paramSpec;
			SecretKey passwordKey;

			paramSpec = new PBEParameterSpec(salt, 20);
			PBEKeySpec keySpec = new PBEKeySpec(password.toCharArray());
			SecretKeyFactory kf = SecretKeyFactory.getInstance("PBEWithMD5AndDES");
			passwordKey = kf.generateSecret(keySpec);
			c = Cipher.getInstance("PBEWithMD5AndDES");

			c.init(Cipher.DECRYPT_MODE, passwordKey, paramSpec);

			// Read the serialized sealed object from disk.
			ByteArrayInputStream inputstream = new ByteArrayInputStream(cipherText);
			ObjectInputStream objectinputstream = new ObjectInputStream(inputstream);
			SealedObject sealedobject = (SealedObject) objectinputstream.readObject();
			clearText = (String)sealedobject.getObject(c);
		}catch(Exception e){

		}
		return clearText;

	}
}
