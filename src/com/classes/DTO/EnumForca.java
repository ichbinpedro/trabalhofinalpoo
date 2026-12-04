package com.classes.DTO;

public enum EnumForca {

	PPP("ppp", 1),
	PP("pp", 2),
	P("p", 3),
	MP("mp", 4),
	MF("mf", 5),
	F("f", 6),
	FF("ff", 7),
	FFF("fff", 8);

	private final String tag;
	private final int intensidade;

	EnumForca(String tag, int intensidade) {
		this.tag = tag;
		this.intensidade = intensidade;
	}

	public String getTag() {
		return tag;
	}

	public int getIntensidade() {
		return intensidade;
	}
}
