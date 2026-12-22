package com.mjplayer.desktop.radio

data class DesktopRadioStation(
    val name: String,
    val city: String,
    val frequency: String,
    val streamUrl: String,
    val category: String = "Akashvani"
) {
    val key: String get() = "$name|$city"
}

/** User-configured Tamil Nadu internet stations. These are internet streams, not an FM tuner. */
val tamilInternetStations = listOf(
    DesktopRadioStation("Suryan FM", "Chennai", "93.5 MHz", "http://radios.crabdance.com:8002/2", "Private FM"),
    DesktopRadioStation("Hello FM", "Chennai", "106.4 MHz", "http://radios.crabdance.com:8002/3", "Private FM"),
    DesktopRadioStation("Radio Mirchi", "Chennai", "98.3 MHz", "http://radios.crabdance.com:8002/1", "Private FM"),
    DesktopRadioStation("Akashvani Tamil Nadu", "Tamil Nadu", "720 kHz", "https://radio.wavespb.com/live/d533f2af4f49bd6f/d533f2af4f49bd6f.m3u8"),
    DesktopRadioStation("FM Gold Chennai", "Chennai", "100.1 MHz", "https://radio.wavespb.com/live/84ad819b3f45dc08/84ad819b3f45dc08.m3u8"),
    DesktopRadioStation("FM Rainbow Chennai", "Chennai", "101.4 MHz", "https://radio.wavespb.com/live/b20ff2fc0bb34b3d/b20ff2fc0bb34b3d.m3u8"),
    DesktopRadioStation("VB Tamil Chennai", "Chennai", "102.3 MHz", "https://radio.wavespb.com/live/f893db91dedcb4ab/f893db91dedcb4ab.m3u8"),
    DesktopRadioStation("Akashvani Coimbatore", "Coimbatore", "999 kHz", "https://radio.wavespb.com/live/a6eec8ec7d6ee49d/a6eec8ec7d6ee49d.m3u8"),
    DesktopRadioStation("FM Rainbow Coimbatore", "Coimbatore", "103.0 MHz", "https://radio.wavespb.com/live/3622d8d5aa1809b2/3622d8d5aa1809b2.m3u8"),
    DesktopRadioStation("Akashvani Dharmapuri", "Dharmapuri", "102.5 MHz", "https://radio.wavespb.com/live/36378083c1be092b/36378083c1be092b.m3u8"),
    DesktopRadioStation("Akashvani Kodaikanal", "Kodaikanal", "100.5 MHz", "https://radio.wavespb.com/live/eef8fc0421c2cc48/eef8fc0421c2cc48.m3u8"),
    DesktopRadioStation("Akashvani Madurai", "Madurai", "1269 kHz", "https://radio.wavespb.com/live/5c28fdbb318c1f13/5c28fdbb318c1f13.m3u8"),
    DesktopRadioStation("Akashvani Madurai FM", "Madurai", "103.3 MHz", "https://radio.wavespb.com/live/f910c4cf0415b953/f910c4cf0415b953.m3u8"),
    DesktopRadioStation("FM Nagercoil Kumari", "Nagercoil", "101.0 MHz", "https://radio.wavespb.com/live/10c64309264eb009/10c64309264eb009.m3u8"),
    DesktopRadioStation("Akashvani Ooty", "Ooty", "101.8 MHz", "https://radio.wavespb.com/live/e2ac3971fdada7d1/e2ac3971fdada7d1.m3u8"),
    DesktopRadioStation("Akashvani Tiruchirappalli", "Tiruchirappalli", "936 kHz", "https://radio.wavespb.com/live/bd8f073da8cde368/bd8f073da8cde368.m3u8"),
    DesktopRadioStation("Akashvani Tiruchirappalli FM", "Tiruchirappalli", "102.1 MHz", "https://radio.wavespb.com/live/340834aaac8e1081/340834aaac8e1081.m3u8"),
    DesktopRadioStation("Akashvani Tirunelveli", "Tirunelveli", "1197 kHz", "https://radio.wavespb.com/live/ee7f2a29ab3b6bf9/ee7f2a29ab3b6bf9.m3u8")
)
