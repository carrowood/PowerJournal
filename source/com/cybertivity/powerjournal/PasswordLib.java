package com.cybertivity.powerjournal;
import java.security.*;
import java.text.*;
import java.util.*;

/**
 * Title:        PowerJournal
 * Description:  $Id: PasswordLib.java,v 1.2 2004/06/20 04:24:00 chris Exp $
 * Copyright:    Copyright (c) 2001-2004
 * Company:      <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created November 30, 2001
 * @version 1.0
 */

public class PasswordLib {

	public static String hashPassword(String tryPassword)
			 throws java.security.NoSuchAlgorithmException {

		if (tryPassword == null) {
			throw new NoSuchAlgorithmException("Null Password");
		}
		try {
			String hashedPassword = "";
			MessageDigest algorithm = null;
			algorithm = MessageDigest.getInstance("SHA-1");
			algorithm.reset();
			byte[] tempbuffer = tryPassword.getBytes();
			// create byte[] array
			algorithm.update(tempbuffer);
			//hash it
			byte[] digestedBytes = algorithm.digest();

			//Now Base64 encode this so it will go nicely in the database
			byte[] base64Buffer = (Base64.encode(digestedBytes)).getBytes();

			for (int i = 0; i < base64Buffer.length; i++) {
				//create String in loop
				hashedPassword = hashedPassword + (char) base64Buffer[i];
			}

			return hashedPassword;
			//return
		} catch (NoSuchAlgorithmException ex) {
			throw new NoSuchAlgorithmException("NoSuchAlgorithmException" + ex);
		}

	}
}
