package com.vhsnik.guitarmanager.data.network.model

import com.squareup.moshi.Json

enum class PedalTypesDto(val weight: Int, val chainZone: ChainZoneDto) {
    @Json(name = "TUNER") TUNER(10, ChainZoneDto.PRE_AMP),
    @Json(name="OCTAVER") OCTAVER(12, ChainZoneDto.PRE_AMP),
    @Json(name="PITCH_SHIFTER")PITCH_SHIFTER(14, ChainZoneDto.PRE_AMP),
    @Json(name="HARMONIZER")HARMONIZER(16, ChainZoneDto.PRE_AMP),

    @Json(name="WAH")WAH(18, ChainZoneDto.PRE_AMP),
    @Json(name="AUTO_WAH")AUTO_WAH(19, ChainZoneDto.PRE_AMP),
    @Json(name="TALK_BOX")TALK_BOX(20, ChainZoneDto.PRE_AMP),
    @Json(name="COMPRESSOR")COMPRESSOR(22, ChainZoneDto.PRE_AMP),
    @Json(name="SUSTAIN")SUSTAIN(24, ChainZoneDto.PRE_AMP),

    @Json(name="BOOST")BOOST(25, ChainZoneDto.PRE_AMP),
    @Json(name="OVERDRIVE")OVERDRIVE(26, ChainZoneDto.PRE_AMP),
    @Json(name="DISTORTION")DISTORTION(28, ChainZoneDto.PRE_AMP),
    @Json(name="FUZZ")FUZZ(30, ChainZoneDto.PRE_AMP),

    @Json(name="NOISE_GATE")NOISE_GATE(32, ChainZoneDto.PRE_AMP),

    @Json(name="VOLUME")VOLUME(34, ChainZoneDto.PRE_AMP),
    @Json(name="EQ")EQ(36, ChainZoneDto.PRE_AMP),

    @Json(name="PHASER")PHASER(38, ChainZoneDto.FX_LOOP),
    @Json(name="FLANGER")FLANGER(40, ChainZoneDto.FX_LOOP),
    @Json(name="CHORUS")CHORUS(42, ChainZoneDto.FX_LOOP),
    @Json(name="TREMOLO")TREMOLO(44, ChainZoneDto.FX_LOOP),

    @Json(name="DELAY")DELAY(46, ChainZoneDto.FX_LOOP),
    @Json(name="REVERB")REVERB(48, ChainZoneDto.FX_LOOP),

    @Json(name="LOOPER")LOOPER(50, ChainZoneDto.FX_LOOP);
}