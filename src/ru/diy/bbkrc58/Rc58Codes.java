package ru.diy.bbkrc58;

public final class Rc58Codes {
    private Rc58Codes() {}
    public static final int CARRIER_HZ    = 38000;
    public static final int SYS_ADDR      = 0x42BD;
    public static final boolean LSB_FIRST = false;

    public static final int STANDBY = 0x50, INPUT = 0x08, MUTE = 0x60, MODE = 0x48, DEFAULT = 0x00;
    public static final int VOL_UP  = 0xE0, VOL_DN  = 0x68;
    public static final int BASS_UP = 0x90, BASS_DN = 0xD0;
    public static final int TREB_UP = 0x88, TREB_DN = 0xC8;
    public static final int SURR_UP = 0x40, SURR_DN = 0x20;
    public static final int CENT_UP = 0xC0, CENT_DN = 0xA0;
    public static final int SW_UP   = 0xB0, SW_DN   = 0x10;
}
