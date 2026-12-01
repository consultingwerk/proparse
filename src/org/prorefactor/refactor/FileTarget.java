/** 11-May-07 by John Green
 * 
 * Copyright (C) 2007 Joanju Software
 * All rights reserved. This program and the accompanying materials 
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package org.prorefactor.refactor;

import java.io.Serializable;

/** A simple, sortable data structure for file, line, and column.
 * I use this as a key for JDBM records.
 */
public class FileTarget implements Comparable, Serializable {

	/** Filename used for sorting as input, so you might want to input canonicalpath. */
	public FileTarget(String filename, int line, int column) {
		this.filename = filename;
		this.line = line;
		this.column = column;
	}

	public String filename;
	public int line;
	public int column;
	private static final long serialVersionUID = 1L;

	
	public int compareTo(Object o2) {
		FileTarget that = (FileTarget)o2;
		int ret;
		ret = filename.compareTo(that.filename);
		if (ret!=0) return ret;
		ret = line - that.line;
		if (ret!=0) return ret;
		return column - that.column;
	}

	
	@Override
	public boolean equals(Object obj) {
		if (! (obj instanceof FileTarget)) return false;
		FileTarget that = (FileTarget)obj;
		return filename.equals(that.filename) && line==that.line && column==that.column;
	}
	
	
	@Override
	public int hashCode() {
		return filename.hashCode() * 65537 + line * 257 * column;
	}

	
	/** Returns the target as a JSON object: {"file":"...","line":n,"col":n}
	 * (SCL-6417: written without the json.org library). */
	@Override
	public String toString() {
		return "{\"file\":" + quoteJson(filename) + ",\"line\":" + line + ",\"col\":" + column + "}";
	}


	/** Returns a string as a quoted JSON string literal (null as the JSON null value). */
	private static String quoteJson(String s) {
		if (s==null) return "null";
		StringBuilder sb = new StringBuilder(s.length() + 2);
		sb.append('"');
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
			case '"':  sb.append("\\\""); break;
			case '\\': sb.append("\\\\"); break;
			case '\b': sb.append("\\b"); break;
			case '\f': sb.append("\\f"); break;
			case '\n': sb.append("\\n"); break;
			case '\r': sb.append("\\r"); break;
			case '\t': sb.append("\\t"); break;
			default:
				if (c < 0x20) {
					sb.append(String.format("\\u%04x", (int) c));
				} else {
					sb.append(c);
				}
			}
		}
		sb.append('"');
		return sb.toString();
	}

	
}
