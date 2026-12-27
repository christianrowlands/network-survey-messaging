package com.craxiom.messaging;

import com.craxiom.messaging.bluetooth.AddressType;
import com.craxiom.messaging.bluetooth.SupportedTechnologies;
import com.craxiom.messaging.bluetooth.Technology;
import com.craxiom.messaging.gnss.Constellation;
import com.craxiom.messaging.phonestate.Domain;
import com.craxiom.messaging.phonestate.NetworkType;
import com.craxiom.messaging.phonestate.SimState;
import com.craxiom.messaging.watchlist.*;
import com.craxiom.messaging.wifi.*;
import com.google.protobuf.*;
import com.google.protobuf.util.JsonFormat;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for converting the protobuf objects to JSON strings. The resulting JSON strings must match the schema outlined
 * in the Network Survey Messaging API. See the asyncapi yaml file and the HTML definition (https://messaging.networksurvey.app/)
 */
public class JsonConversionTest {
    // the following constants are from network_survey_messaging.yaml
    private static final String DEVICE_SERIAL = "1234";
    private static final String DEVICE_NAME = "Craxiom Pixel";
    private static final String DEVICE_TIME = "1996-12-19T16:39:57-08:00";
    private static final double LATITUDE = 51.470334;
    private static final double LONGITUDE = -0.486594;
    private static final float ALTITUDE = 13.3f;
    private static final String MISSION_ID = "Survey1 20200724-154325";
    private static final String RAW_MESSAGE = "FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==";
    private static final int ACCURACY = 40;
    private static final double FLOAT_TOLERANCE = 0.0001;

    // Wi-Fi client record example values, from the 2.7.0 wifiClientRecord message examples
    private static final String CLIENT_DEVICE_SERIAL = "8C2E1F7A";
    private static final String CLIENT_DEVICE_NAME = "Survey Pixel";
    private static final String CLIENT_DEVICE_TIME = "2026-11-05T19:03:07.25Z";
    private static final double CLIENT_LATITUDE = 38.889484;
    private static final double CLIENT_LONGITUDE = -77.035278;
    private static final float CLIENT_ALTITUDE = 21.3f;
    private static final String CLIENT_MISSION_ID = "NS 8C2E1F7A 20261105-190000";
    private static final int CLIENT_ACCURACY = 5;
    private static final String CLIENT_SOURCE_ADDRESS = "0a:11:22:33:44:55";
    private static final String CLIENT_BSSID = "02:00:5e:00:53:02";
    private static final String CLIENT_JSON = "{\"version\":\"2.7.0\",\"messageType\":\"WifiClientRecord\",\"data\":{\"deviceSerialNumber\":\"8C2E1F7A\",\"deviceName\":\"Survey Pixel\",\"deviceTime\":\"2026-11-05T19:03:07.25Z\",\"latitude\":38.889484,\"longitude\":-77.035278,\"altitude\":21.3,\"missionId\":\"NS 8C2E1F7A 20261105-190000\",\"recordNumber\":4,\"accuracy\":5,\"sourceAddress\":\"0a:11:22:33:44:55\",\"bssid\":\"02:00:5e:00:53:02\",\"channel\":36,\"frequencyMhz\":5180,\"signalStrength\":-55.0,\"snr\":37.0,\"frameTypes\":[\"DATA\",\"NULL_DATA\"],\"locationAge\":800,\"speed\":1.25}}";

    private final JsonFormat.Printer jsonFormatter = JsonFormat.printer().omittingInsignificantWhitespace();
    private final JsonFormat.Parser jsonParser = JsonFormat.parser();

    @Test
    public void testGsmToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"GsmRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"mcc\":310,\"mnc\":410,\"lac\":174,\"ci\":47241,\"arfcn\":557,\"bsic\":25,\"signalStrength\":-73.0,\"ta\":4,\"servingCell\":false,\"provider\":\"ATT\",\"plmn\":\"310-410\"}}";

        final GsmRecord.Builder recordBuilder = GsmRecord.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("GsmRecord");

        final GsmRecordData.Builder dataBuilder = GsmRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("Craxiom Pixel");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setMcc(Int32Value.newBuilder().setValue(310).build());
        dataBuilder.setMnc(Int32Value.newBuilder().setValue(410).build());
        dataBuilder.setPlmn(StringValue.of("310-410"));
        dataBuilder.setLac(Int32Value.newBuilder().setValue(174).build());
        dataBuilder.setCi(Int32Value.newBuilder().setValue(47241).build());
        dataBuilder.setArfcn(Int32Value.newBuilder().setValue(557).build());
        dataBuilder.setBsic(Int32Value.newBuilder().setValue(25).build());
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-73).build());
        dataBuilder.setTa(Int32Value.newBuilder().setValue(4).build());
        dataBuilder.setServingCell(BoolValue.newBuilder().setValue(false).build());
        dataBuilder.setProvider("ATT");

        recordBuilder.setData(dataBuilder);

        final GsmRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testGsmFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"GsmRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey2 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"mcc\":310,\"mnc\":410,\"lac\":174,\"ci\":47241,\"arfcn\":557,\"bsic\":25,\"signalStrength\":-73.0,\"ta\":4,\"servingCell\":false,\"provider\":\"ATT\",\"plmn\":\"310-410\"}}";

        final GsmRecord.Builder builder = GsmRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final GsmRecord convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("GsmRecord", convertedRecord.getMessageType());

        final GsmRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("Craxiom Pixel", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey2 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(1, data.getGroupNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(310, data.getMcc().getValue());
        assertEquals(410, data.getMnc().getValue());
        assertEquals("310-410", data.getPlmn().getValue());
        assertEquals(174, data.getLac().getValue());
        assertEquals(47241, data.getCi().getValue());
        assertEquals(557, data.getArfcn().getValue());
        assertEquals(25, data.getBsic().getValue());
        assertEquals(-73, data.getSignalStrength().getValue());
        assertEquals(4, data.getTa().getValue());
        assertFalse(data.getServingCell().getValue());
        assertEquals("ATT", data.getProvider());
    }

    @Test
    public void testPlmnWithLeadingZeroMnc() {
        // Demonstrates the core value of the plmn field: MNC "01" is preserved as a string
        // whereas the legacy int mnc field loses the leading zero (mnc=1).
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"GsmRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Test\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"mcc\":310,\"mnc\":1,\"plmn\":\"310-01\"}}";

        final GsmRecord.Builder builder = GsmRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final GsmRecord convertedRecord = builder.build();
        final GsmRecordData data = convertedRecord.getData();

        // The int mnc field loses the leading zero
        assertEquals(1, data.getMnc().getValue());
        // The plmn field preserves it
        assertEquals("310-01", data.getPlmn().getValue());
    }

    @Test
    public void testCdmaToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"CdmaRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"My Device\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"How much wood can a woodchuck chuck\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"sid\":139,\"nid\":4,\"zone\":232,\"bsid\":12731,\"channel\":384,\"pnOffset\":136,\"signalStrength\":-73.0,\"ecio\":-11.4,\"servingCell\":false,\"provider\":\"Verizon\"}}";

        final CdmaRecord.Builder recordBuilder = CdmaRecord.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("CdmaRecord");

        final CdmaRecordData.Builder dataBuilder = CdmaRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("My Device");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("How much wood can a woodchuck chuck");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setSid(Int32Value.newBuilder().setValue(139).build());
        dataBuilder.setNid(Int32Value.newBuilder().setValue(4).build());
        dataBuilder.setZone(Int32Value.newBuilder().setValue(232).build());
        dataBuilder.setBsid(Int32Value.newBuilder().setValue(12731).build());
        dataBuilder.setChannel(Int32Value.newBuilder().setValue(384).build());
        dataBuilder.setPnOffset(Int32Value.newBuilder().setValue(136).build());
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-73).build());
        dataBuilder.setEcio(FloatValue.newBuilder().setValue(-11.4f).build());
        dataBuilder.setServingCell(BoolValue.newBuilder().setValue(false).build());
        dataBuilder.setProvider("Verizon");

        recordBuilder.setData(dataBuilder);

        final CdmaRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testCdmaFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"CdmaRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"My Device\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"How much wood can a woodchuck chuck\",\"recordNumber\":509,\"groupNumber\":155,\"accuracy\":40,\"sid\":139,\"nid\":4,\"zone\":232,\"bsid\":12731,\"channel\":384,\"pnOffset\":136,\"signalStrength\":-73.0,\"ecio\":-11.4,\"servingCell\":false,\"provider\":\"Verizon\"}}";

        final CdmaRecord.Builder builder = CdmaRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final CdmaRecord convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("CdmaRecord", convertedRecord.getMessageType());

        final CdmaRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("My Device", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("How much wood can a woodchuck chuck", data.getMissionId());
        assertEquals(509, data.getRecordNumber());
        assertEquals(155, data.getGroupNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(139, data.getSid().getValue());
        assertEquals(4, data.getNid().getValue());
        assertEquals(232, data.getZone().getValue());
        assertEquals(12731, data.getBsid().getValue());
        assertEquals(384, data.getChannel().getValue());
        assertEquals(136, data.getPnOffset().getValue());
        assertEquals(-73, data.getSignalStrength().getValue());
        assertEquals(-11.4, data.getEcio().getValue(), FLOAT_TOLERANCE);
        assertFalse(data.getServingCell().getValue());
        assertEquals("Verizon", data.getProvider());
    }

    @Test
    public void testUmtsToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"UmtsRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Big Phone\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"COW13 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"mcc\":310,\"mnc\":260,\"lac\":65535,\"cid\":61381,\"uarfcn\":9800,\"psc\":141,\"rscp\":-73.0,\"signalStrength\":-73.0,\"ecno\":-9.6,\"servingCell\":true,\"provider\":\"T-Mobile\",\"plmn\":\"310-260\"}}";

        final UmtsRecord.Builder recordBuilder = UmtsRecord.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("UmtsRecord");

        final UmtsRecordData.Builder dataBuilder = UmtsRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("Big Phone");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("COW13 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setMcc(Int32Value.newBuilder().setValue(310).build());
        dataBuilder.setMnc(Int32Value.newBuilder().setValue(260).build());
        dataBuilder.setPlmn(StringValue.of("310-260"));
        dataBuilder.setLac(Int32Value.newBuilder().setValue(65535).build());
        dataBuilder.setCid(Int32Value.newBuilder().setValue(61381).build());
        dataBuilder.setUarfcn(Int32Value.newBuilder().setValue(9800).build());
        dataBuilder.setPsc(Int32Value.newBuilder().setValue(141).build());
        dataBuilder.setRscp(FloatValue.newBuilder().setValue(-73).build());
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-73).build());
        dataBuilder.setServingCell(BoolValue.newBuilder().setValue(true).build());
        dataBuilder.setEcno(FloatValue.newBuilder().setValue(-9.6f).build());
        dataBuilder.setProvider("T-Mobile");

        recordBuilder.setData(dataBuilder);

        final UmtsRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testUmtsFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"UmtsRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Big Phone\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"COW13 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"mcc\":310,\"mnc\":260,\"lac\":65535,\"cid\":61381,\"uarfcn\":9800,\"psc\":141,\"rscp\":-73.0,\"signalStrength\":-73.0,\"servingCell\":true,\"provider\":\"T-Mobile\",\"plmn\":\"310-260\"}}";

        final UmtsRecord.Builder builder = UmtsRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final UmtsRecord convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("UmtsRecord", convertedRecord.getMessageType());

        final UmtsRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("Big Phone", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("COW13 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(1, data.getGroupNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(310, data.getMcc().getValue());
        assertEquals(260, data.getMnc().getValue());
        assertEquals("310-260", data.getPlmn().getValue());
        assertEquals(65535, data.getLac().getValue());
        assertEquals(61381, data.getCid().getValue());
        assertEquals(9800, data.getUarfcn().getValue());
        assertEquals(141, data.getPsc().getValue());
        assertEquals(-73, data.getRscp().getValue());
        assertEquals(-73, data.getSignalStrength().getValue());
        assertTrue(data.getServingCell().getValue());
        assertEquals("T-Mobile", data.getProvider());
    }

    @Test
    public void testLteToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"LteRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"mcc\":311,\"mnc\":480,\"tac\":52803,\"eci\":52824577,\"earfcn\":5230,\"pci\":234,\"rsrp\":-107.0,\"rsrq\":-11.0,\"ta\":27,\"servingCell\":true,\"lteBandwidth\":\"MHZ_10\",\"provider\":\"Verizon\",\"signalStrength\":-88.5,\"cqi\":9,\"snr\":19.0,\"plmn\":\"311-480\"}}";

        final LteRecord.Builder recordBuilder = LteRecord.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("LteRecord");

        final LteRecordData.Builder dataBuilder = LteRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("Craxiom Pixel");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setMcc(Int32Value.newBuilder().setValue(311).build());
        dataBuilder.setMnc(Int32Value.newBuilder().setValue(480).build());
        dataBuilder.setPlmn(StringValue.of("311-480"));
        dataBuilder.setTac(Int32Value.newBuilder().setValue(52803).build());
        dataBuilder.setEci(Int32Value.newBuilder().setValue(52824577).build());
        dataBuilder.setEarfcn(Int32Value.newBuilder().setValue(5230).build());
        dataBuilder.setPci(Int32Value.newBuilder().setValue(234).build());
        dataBuilder.setRsrp(FloatValue.newBuilder().setValue(-107).build());
        dataBuilder.setRsrq(FloatValue.newBuilder().setValue(-11).build());
        dataBuilder.setTa(Int32Value.newBuilder().setValue(27).build());
        dataBuilder.setServingCell(BoolValue.newBuilder().setValue(true).build());
        dataBuilder.setLteBandwidth(LteBandwidth.MHZ_10);
        dataBuilder.setProvider("Verizon");
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-88.5f).build());
        dataBuilder.setCqi(Int32Value.newBuilder().setValue(9).build());
        dataBuilder.setSnr(FloatValue.newBuilder().setValue(19).build());

        recordBuilder.setData(dataBuilder);

        final LteRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testLteFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"LteRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"mcc\":311,\"mnc\":480,\"tac\":52803,\"eci\":52824577,\"earfcn\":5230,\"pci\":234,\"rsrp\":-107.0,\"rsrq\":-11.0,\"ta\":27,\"servingCell\":true,\"lteBandwidth\":\"MHZ_10\",\"provider\":\"Verizon\",\"cqi\":3,\"snr\":-8,\"plmn\":\"311-480\"}}";

        final LteRecord.Builder builder = LteRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final LteRecord convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("LteRecord", convertedRecord.getMessageType());

        final LteRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("Craxiom Pixel", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(1, data.getGroupNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(311, data.getMcc().getValue());
        assertEquals(480, data.getMnc().getValue());
        assertEquals("311-480", data.getPlmn().getValue());
        assertEquals(52803, data.getTac().getValue());
        assertEquals(52824577, data.getEci().getValue());
        assertEquals(5230, data.getEarfcn().getValue());
        assertEquals(234, data.getPci().getValue());
        assertEquals(-107, data.getRsrp().getValue());
        assertEquals(-11, data.getRsrq().getValue());
        assertEquals(27, data.getTa().getValue());
        assertTrue(data.getServingCell().getValue());
        assertEquals(LteBandwidth.MHZ_10, data.getLteBandwidth());
        assertEquals("Verizon", data.getProvider());
        assertEquals(3, data.getCqi().getValue());
        assertEquals(-8, data.getSnr().getValue());
    }

    @Test
    public void testNrToJson() {
        final String expectedJson = getNrJson();

        final NrRecord.Builder recordBuilder = NrRecord.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("NrRecord");

        final NrRecordData.Builder dataBuilder = NrRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setLatitude(LATITUDE);
        dataBuilder.setLongitude(LONGITUDE);
        dataBuilder.setAltitude(ALTITUDE);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(1);
        dataBuilder.setAccuracy(ACCURACY);

        dataBuilder.setMcc(getInt32(311));
        dataBuilder.setMnc(getInt32(480));
        dataBuilder.setPlmn(StringValue.of("311-480"));
        dataBuilder.setTac(getInt32(52803));
        dataBuilder.setNci(Int64Value.newBuilder().setValue(52824577).build());
        dataBuilder.setNarfcn(getInt32(5230));
        dataBuilder.setPci(getInt32(234));
        dataBuilder.setSsRsrp(getFloatValue(-107.1f));
        dataBuilder.setSsRsrq(getFloatValue(-11.5f));
        dataBuilder.setSsSinr(getFloatValue(14.5f));
        dataBuilder.setCsiRsrp(getFloatValue(-107.1f));
        dataBuilder.setCsiRsrq(getFloatValue(-11.5f));
        dataBuilder.setCsiSinr(getFloatValue(14.5f));
        dataBuilder.setTa(getInt32(14));
        dataBuilder.setServingCell(BoolValue.newBuilder().setValue(true).build());
        dataBuilder.setProvider("Verizon");

        recordBuilder.setData(dataBuilder);

        final NrRecord record = recordBuilder.build();

        assertJsonEquals(expectedJson, record);
    }

    @Test
    public void testNrRecordFromJson() {
        final String inputJson = getNrJson();

        final NrRecord.Builder builder = NrRecord.newBuilder();
        assertJsonMerge(inputJson, builder);

        final NrRecord convertedRecord = builder.build();
        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("NrRecord", convertedRecord.getMessageType());

        final NrRecordData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(LATITUDE, data.getLatitude());
        assertEquals(LONGITUDE, data.getLongitude());
        assertEquals(ALTITUDE, data.getAltitude());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(1, data.getGroupNumber());
        assertEquals(ACCURACY, data.getAccuracy());

        assertEquals(311, data.getMcc().getValue());
        assertEquals(480, data.getMnc().getValue());
        assertEquals("311-480", data.getPlmn().getValue());
        assertEquals(52803, data.getTac().getValue());
        assertEquals(52824577, data.getNci().getValue());
        assertEquals(5230, data.getNarfcn().getValue());
        assertEquals(234, data.getPci().getValue());
        assertEquals(-107.1f, data.getSsRsrp().getValue());
        assertEquals(-11.5f, data.getSsRsrq().getValue());
        assertEquals(14.5f, data.getSsSinr().getValue());
        assertEquals(-107.1f, data.getCsiRsrp().getValue());
        assertEquals(-11.5f, data.getCsiRsrq().getValue());
        assertEquals(14.5f, data.getCsiSinr().getValue());
        assertTrue(data.getServingCell().getValue());
        assertEquals("Verizon", data.getProvider());
    }

    /**
     * The satellite field is only ever sent as true, so a record without it must stay without it: absent means
     * "not known", which is a different answer from false.
     */
    @Test
    public void testNonTerrestrialCell() throws InvalidProtocolBufferException {
        final String lteJson = "{\"data\":{\"plmn\":\"310-830\",\"nonTerrestrialNetwork\":true}}";
        final LteRecord.Builder lte = LteRecord.newBuilder();
        jsonParser.merge(lteJson, lte);
        assertTrue(lte.getData().getNonTerrestrialNetwork().getValue());
        assertTrue(jsonFormatter.print(lte).contains("\"nonTerrestrialNetwork\":true"));

        final String nrJson = "{\"data\":{\"plmn\":\"310-830\",\"nonTerrestrialNetwork\":true}}";
        final NrRecord.Builder nr = NrRecord.newBuilder();
        jsonParser.merge(nrJson, nr);
        assertTrue(nr.getData().getNonTerrestrialNetwork().getValue());
        assertTrue(jsonFormatter.print(nr).contains("\"nonTerrestrialNetwork\":true"));

        final LteRecord.Builder unknown = LteRecord.newBuilder();
        jsonParser.merge("{\"data\":{\"plmn\":\"310-260\"}}", unknown);
        assertFalse(unknown.getData().hasNonTerrestrialNetwork());
        assertFalse(jsonFormatter.print(unknown).contains("nonTerrestrialNetwork"));
    }

    @Test
    public void testWifiBeaconToJson() {
        final String expectedJson = "{\"version\":\"0.13.0\",\"messageType\":\"WifiBeaconRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"WiFi Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":40,\"sourceAddress\":\"68:7F:74:B0:14:98\",\"destinationAddress\":\"68:7F:74:B0:14:22\",\"bssid\":\"68:7F:74:B0:14:98\",\"beaconInterval\":100,\"serviceSetType\":\"BSS\",\"ssid\":\"My Wi-Fi Network\",\"supportedRates\":\"1; 2; 5.5; 11; 18; 24; 36; 54\",\"extendedSupportedRates\":\"6; 9; 12; 48\",\"cipherSuites\":[\"TKIP\",\"CCMP\"],\"akmSuites\":[\"OPEN\"],\"encryptionType\":\"WPA_WPA2\",\"wps\":true,\"channel\":2,\"frequencyMhz\":2417,\"signalStrength\":-58.5,\"snr\":26.7,\"nodeType\":\"AP\",\"standard\":\"IEEE80211N\",\"passpoint\":true,\"bandwidth\":\"MHZ_160\"}}";

        final WifiBeaconRecord.Builder recordBuilder = WifiBeaconRecord.newBuilder();
        recordBuilder.setVersion("0.13.0");
        recordBuilder.setMessageType("WifiBeaconRecord");

        final WifiBeaconRecordData.Builder dataBuilder = WifiBeaconRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("WiFi Pixel");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setSourceAddress("68:7F:74:B0:14:98");
        dataBuilder.setDestinationAddress("68:7F:74:B0:14:22");
        dataBuilder.setBssid("68:7F:74:B0:14:98");
        dataBuilder.setBeaconInterval(Int32Value.newBuilder().setValue(100).build());
        dataBuilder.setServiceSetType(ServiceSetType.BSS);
        dataBuilder.setSsid("My Wi-Fi Network");
        dataBuilder.setSupportedRates("1; 2; 5.5; 11; 18; 24; 36; 54");
        dataBuilder.setExtendedSupportedRates("6; 9; 12; 48");
        dataBuilder.addAllCipherSuites(Arrays.asList(CipherSuite.TKIP, CipherSuite.CCMP));
        dataBuilder.addAllAkmSuites(Collections.singletonList(AkmSuite.OPEN));
        dataBuilder.setEncryptionType(EncryptionType.WPA_WPA2);
        dataBuilder.setWps(BoolValue.newBuilder().setValue(true).build());
        dataBuilder.setPasspoint(BoolValue.newBuilder().setValue(true).build());
        dataBuilder.setChannel(Int32Value.newBuilder().setValue(2).build());
        dataBuilder.setFrequencyMhz(Int32Value.newBuilder().setValue(2417).build());
        dataBuilder.setBandwidth(WifiBandwidth.MHZ_160);
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-58.5f).build());
        dataBuilder.setSnr(FloatValue.newBuilder().setValue(26.7f).build());
        dataBuilder.setNodeType(NodeType.AP);
        dataBuilder.setStandard(Standard.IEEE80211N);

        recordBuilder.setData(dataBuilder);

        final WifiBeaconRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testWifiBeaconFromJson() {
        final String inputJson = "{\"version\":\"0.13.0\",\"messageType\":\"WifiBeaconRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"WiFi Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":40,\"sourceAddress\":\"68:7F:74:B0:14:98\",\"destinationAddress\":\"68:7F:74:B0:14:22\",\"bssid\":\"68:7F:74:B0:14:98\",\"beaconInterval\":100,\"serviceSetType\":\"BSS\",\"ssid\":\"My Wi-Fi Network\",\"supportedRates\":\"1; 2; 5.5; 11; 18; 24; 36; 54\",\"extendedSupportedRates\":\"6; 9; 12; 48\",\"cipherSuites\":[\"TKIP\",\"CCMP\"],\"akmSuites\":[\"OPEN\"],\"encryptionType\":\"WPA_WPA2\",\"wps\":true,\"channel\":2,\"frequencyMhz\":2417,\"signalStrength\":-58.5,\"snr\":26.7,\"nodeType\":\"AP\",\"standard\":\"IEEE80211N\",\"passpoint\":true,\"bandwidth\":\"MHZ_160\"}}";

        final WifiBeaconRecord.Builder builder = WifiBeaconRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final WifiBeaconRecord convertedRecord = builder.build();

        assertEquals("0.13.0", convertedRecord.getVersion());
        assertEquals("WifiBeaconRecord", convertedRecord.getMessageType());

        final WifiBeaconRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("WiFi Pixel", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals("68:7F:74:B0:14:98", data.getSourceAddress());
        assertEquals("68:7F:74:B0:14:22", data.getDestinationAddress());
        assertEquals("68:7F:74:B0:14:98", data.getBssid());
        assertEquals(100, data.getBeaconInterval().getValue());
        assertEquals(ServiceSetType.BSS, data.getServiceSetType());
        assertEquals("My Wi-Fi Network", data.getSsid());
        assertEquals("1; 2; 5.5; 11; 18; 24; 36; 54", data.getSupportedRates());
        assertEquals("6; 9; 12; 48", data.getExtendedSupportedRates());
        assertEquals(Arrays.asList(CipherSuite.TKIP, CipherSuite.CCMP), data.getCipherSuitesList());
        assertEquals(Collections.singletonList(AkmSuite.OPEN), data.getAkmSuitesList());
        assertEquals(EncryptionType.WPA_WPA2, data.getEncryptionType());
        assertTrue(data.getWps().getValue());
        assertTrue(data.getPasspoint().getValue());
        assertEquals(2, data.getChannel().getValue());
        assertEquals(2417, data.getFrequencyMhz().getValue());
        assertEquals(WifiBandwidth.MHZ_160, data.getBandwidth());
        assertEquals(-58.5, data.getSignalStrength().getValue());
        assertEquals(26.7, data.getSnr().getValue(), FLOAT_TOLERANCE);
        assertEquals(NodeType.AP, data.getNodeType());
        assertEquals(Standard.IEEE80211N, data.getStandard());
    }

    @Test
    public void testWifiProbeRequestToJson() {
        final String expectedJson = "{\"version\":\"0.9.0\",\"messageType\":\"WifiProbeRequestRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Kismet Device\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":10,\"sourceAddress\":\"68:7F:74:B0:14:98\",\"destinationAddress\":\"FF:FF:FF:FF:FF:FF\",\"ssid\":\"My Wi-Fi Network\",\"channel\":2,\"frequencyMhz\":2417,\"signalStrength\":-58.5,\"snr\":26.7,\"nodeType\":\"NON_AP_STA\",\"standard\":\"IEEE80211N\"}}";

        final WifiProbeRequestRecord.Builder recordBuilder = WifiProbeRequestRecord.newBuilder();
        recordBuilder.setVersion("0.9.0");
        recordBuilder.setMessageType("WifiProbeRequestRecord");

        final WifiProbeRequestRecordData.Builder dataBuilder = WifiProbeRequestRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("Kismet Device");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setAccuracy(10);
        dataBuilder.setSourceAddress("68:7F:74:B0:14:98");
        dataBuilder.setDestinationAddress("FF:FF:FF:FF:FF:FF");
        dataBuilder.setSsid("My Wi-Fi Network");
        dataBuilder.setChannel(Int32Value.newBuilder().setValue(2).build());
        dataBuilder.setFrequencyMhz(Int32Value.newBuilder().setValue(2417).build());
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-58.5f).build());
        dataBuilder.setSnr(FloatValue.newBuilder().setValue(26.7f).build());
        dataBuilder.setNodeType(NodeType.NON_AP_STA);
        dataBuilder.setStandard(Standard.IEEE80211N);

        recordBuilder.setData(dataBuilder);

        final WifiProbeRequestRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testWifiProbeRequestFromJson() {
        final String inputJson = "{\"version\":\"0.9.0\",\"messageType\":\"WifiProbeRequestRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Kismet Device\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":10,\"sourceAddress\":\"68:7F:74:B0:14:98\",\"destinationAddress\":\"FF:FF:FF:FF:FF:FF\",\"bssid\":\"68:7F:74:B0:14:98\",\"ssid\":\"My Wi-Fi Network\",\"channel\":2,\"frequencyMhz\":2417,\"signalStrength\":-58.5,\"snr\":26.7,\"nodeType\":\"NON_AP_STA\",\"standard\":\"IEEE80211N\"}}";

        final WifiProbeRequestRecord.Builder builder = WifiProbeRequestRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final WifiProbeRequestRecord convertedRecord = builder.build();

        assertEquals("0.9.0", convertedRecord.getVersion());
        assertEquals("WifiProbeRequestRecord", convertedRecord.getMessageType());

        final WifiProbeRequestRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("Kismet Device", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(10, data.getAccuracy());
        assertEquals("68:7F:74:B0:14:98", data.getSourceAddress());
        assertEquals("FF:FF:FF:FF:FF:FF", data.getDestinationAddress());
        assertEquals("68:7F:74:B0:14:98", data.getBssid());
        assertEquals("My Wi-Fi Network", data.getSsid());
        assertEquals(2, data.getChannel().getValue());
        assertEquals(2417, data.getFrequencyMhz().getValue());
        assertEquals(-58.5, data.getSignalStrength().getValue());
        assertEquals(26.7, data.getSnr().getValue(), FLOAT_TOLERANCE);
        assertEquals(NodeType.NON_AP_STA, data.getNodeType());
        assertEquals(Standard.IEEE80211N, data.getStandard());
    }

    @Test
    public void testWifiClientToJson() {
        final WifiClientRecord.Builder recordBuilder = WifiClientRecord.newBuilder();
        recordBuilder.setVersion("2.7.0");
        recordBuilder.setMessageType("WifiClientRecord");

        final WifiClientRecordData.Builder dataBuilder = WifiClientRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber(CLIENT_DEVICE_SERIAL);
        dataBuilder.setDeviceName(CLIENT_DEVICE_NAME);
        dataBuilder.setDeviceTime(CLIENT_DEVICE_TIME);
        dataBuilder.setLatitude(CLIENT_LATITUDE);
        dataBuilder.setLongitude(CLIENT_LONGITUDE);
        dataBuilder.setAltitude(CLIENT_ALTITUDE);
        dataBuilder.setMissionId(CLIENT_MISSION_ID);
        dataBuilder.setRecordNumber(4);
        dataBuilder.setAccuracy(CLIENT_ACCURACY);
        dataBuilder.setSourceAddress(CLIENT_SOURCE_ADDRESS);
        dataBuilder.setBssid(CLIENT_BSSID);
        dataBuilder.setChannel(Int32Value.newBuilder().setValue(36).build());
        dataBuilder.setFrequencyMhz(Int32Value.newBuilder().setValue(5180).build());
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-55f).build());
        dataBuilder.setSnr(FloatValue.newBuilder().setValue(37f).build());
        dataBuilder.addAllFrameTypes(Arrays.asList(ClientFrameType.DATA, ClientFrameType.NULL_DATA));
        dataBuilder.setLocationAge(800);
        dataBuilder.setSpeed(1.25f);

        recordBuilder.setData(dataBuilder);

        final WifiClientRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(CLIENT_JSON, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testWifiClientFromJson() {
        final WifiClientRecord.Builder builder = WifiClientRecord.newBuilder();
        try {
            jsonParser.merge(CLIENT_JSON, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final WifiClientRecord convertedRecord = builder.build();

        assertEquals("2.7.0", convertedRecord.getVersion());
        assertEquals("WifiClientRecord", convertedRecord.getMessageType());

        final WifiClientRecordData data = convertedRecord.getData();
        assertEquals(CLIENT_DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(CLIENT_DEVICE_NAME, data.getDeviceName());
        assertEquals(CLIENT_DEVICE_TIME, data.getDeviceTime());
        assertEquals(CLIENT_LATITUDE, data.getLatitude());
        assertEquals(CLIENT_LONGITUDE, data.getLongitude());
        assertEquals(CLIENT_ALTITUDE, data.getAltitude());
        assertEquals(CLIENT_MISSION_ID, data.getMissionId());
        assertEquals(4, data.getRecordNumber());
        assertEquals(CLIENT_ACCURACY, data.getAccuracy());
        assertEquals(CLIENT_SOURCE_ADDRESS, data.getSourceAddress());
        assertEquals(CLIENT_BSSID, data.getBssid());
        assertEquals(36, data.getChannel().getValue());
        assertEquals(5180, data.getFrequencyMhz().getValue());
        assertEquals(-55.0, data.getSignalStrength().getValue());
        assertEquals(37.0, data.getSnr().getValue(), FLOAT_TOLERANCE);
        assertEquals(Arrays.asList(ClientFrameType.DATA, ClientFrameType.NULL_DATA), data.getFrameTypesList());
        assertEquals(800, data.getLocationAge());
        assertEquals(1.25f, data.getSpeed());
    }

    @Test
    public void testWifiClientProbeOnlyFromJson() {
        // A client that only sent probe requests during the window: no BSSID, no SNR
        final String inputJson = "{\"version\":\"2.7.0\",\"messageType\":\"WifiClientRecord\",\"data\":{\"deviceSerialNumber\":\"8C2E1F7A\",\"deviceName\":\"Survey Pixel\",\"deviceTime\":\"2026-11-05T19:03:09.5Z\",\"missionId\":\"NS 8C2E1F7A 20261105-190000\",\"recordNumber\":5,\"sourceAddress\":\"0a:66:77:88:99:aa\",\"channel\":6,\"frequencyMhz\":2437,\"signalStrength\":-71.0,\"frameTypes\":[\"PROBE_REQUEST\"]}}";

        final WifiClientRecord.Builder builder = WifiClientRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final WifiClientRecordData data = builder.build().getData();
        assertEquals("0a:66:77:88:99:aa", data.getSourceAddress());
        assertEquals("", data.getBssid());
        assertFalse(data.hasSnr());
        assertEquals(Collections.singletonList(ClientFrameType.PROBE_REQUEST), data.getFrameTypesList());

        try {
            assertEquals(inputJson, jsonFormatter.print(builder.build()));
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testWifiDeauthenticationToJson() {
        final String expectedJson = "{\"version\":\"0.9.0\",\"messageType\":\"WifiDeauthenticationRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Kismet Device\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":10,\"sourceAddress\":\"68:7F:74:B0:14:98\",\"destinationAddress\":\"FF:FF:FF:FF:FF:FF\",\"ssid\":\"My Wi-Fi Network\",\"channel\":2,\"frequencyMhz\":2417,\"signalStrength\":-58.5,\"snr\":26.7,\"nodeType\":\"NON_AP_STA\",\"standard\":\"IEEE80211N\",\"reason\":2}}";

        final WifiDeauthenticationRecord.Builder recordBuilder = WifiDeauthenticationRecord.newBuilder();
        recordBuilder.setVersion("0.9.0");
        recordBuilder.setMessageType("WifiDeauthenticationRecord");

        final WifiDeauthenticationRecordData.Builder dataBuilder = WifiDeauthenticationRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("Kismet Device");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setAccuracy(10);
        dataBuilder.setSourceAddress("68:7F:74:B0:14:98");
        dataBuilder.setDestinationAddress("FF:FF:FF:FF:FF:FF");
        dataBuilder.setSsid("My Wi-Fi Network");
        dataBuilder.setReason(2);
        dataBuilder.setChannel(Int32Value.newBuilder().setValue(2).build());
        dataBuilder.setFrequencyMhz(Int32Value.newBuilder().setValue(2417).build());
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-58.5f).build());
        dataBuilder.setSnr(FloatValue.newBuilder().setValue(26.7f).build());
        dataBuilder.setNodeType(NodeType.NON_AP_STA);
        dataBuilder.setStandard(Standard.IEEE80211N);

        recordBuilder.setData(dataBuilder);

        final WifiDeauthenticationRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testWifiDeauthenticationFromJson() {
        final String inputJson = "{\"version\":\"0.9.0\",\"messageType\":\"WifiDeauthenticationRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Kismet Device\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":10,\"sourceAddress\":\"68:7F:74:B0:14:98\",\"destinationAddress\":\"FF:FF:FF:FF:FF:FF\",\"bssid\":\"68:7F:74:B0:14:98\",\"ssid\":\"My Wi-Fi Network\",\"reason\":2,\"channel\":2,\"frequencyMhz\":2417,\"signalStrength\":-58.5,\"snr\":26.7,\"nodeType\":\"NON_AP_STA\",\"standard\":\"IEEE80211N\"}}";

        final WifiDeauthenticationRecord.Builder builder = WifiDeauthenticationRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final WifiDeauthenticationRecord convertedRecord = builder.build();

        assertEquals("0.9.0", convertedRecord.getVersion());
        assertEquals("WifiDeauthenticationRecord", convertedRecord.getMessageType());

        final WifiDeauthenticationRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("Kismet Device", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(10, data.getAccuracy());
        assertEquals("68:7F:74:B0:14:98", data.getSourceAddress());
        assertEquals("FF:FF:FF:FF:FF:FF", data.getDestinationAddress());
        assertEquals("68:7F:74:B0:14:98", data.getBssid());
        assertEquals("My Wi-Fi Network", data.getSsid());
        assertEquals(2, data.getReason());
        assertEquals(2, data.getChannel().getValue());
        assertEquals(2417, data.getFrequencyMhz().getValue());
        assertEquals(-58.5, data.getSignalStrength().getValue());
        assertEquals(26.7, data.getSnr().getValue(), FLOAT_TOLERANCE);
        assertEquals(NodeType.NON_AP_STA, data.getNodeType());
        assertEquals(Standard.IEEE80211N, data.getStandard());
    }

    @Test
    public void testWifiOtaToJson() {
        final String expectedJson = "{\"version\":\"0.12.0\",\"messageType\":\"WifiOtaRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":40,\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\",\"frameType\":0,\"frameSubtype\":4}}";

        final WifiOtaRecord.Builder recordBuilder = WifiOtaRecord.newBuilder();
        recordBuilder.setVersion("0.12.0");
        recordBuilder.setMessageType("WifiOtaRecord");

        final WifiOtaRecordData.Builder dataBuilder = WifiOtaRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setLatitude(LATITUDE);
        dataBuilder.setLongitude(LONGITUDE);
        dataBuilder.setAltitude(ALTITUDE);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setRecordNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setPcapRecord(getSampleByteString());
        dataBuilder.setFrameType(0);
        dataBuilder.setFrameSubtype(4);

        recordBuilder.setData(dataBuilder);

        final WifiOtaRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testWifiOtaFromJson() {
        final String inputJson = "{\"version\":\"0.12.0\",\"messageType\":\"WifiOtaRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":40,\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\",\"frameType\":0,\"frameSubtype\":4}}";

        final WifiOtaRecord.Builder builder = WifiOtaRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final WifiOtaRecord convertedRecord = builder.build();

        assertEquals("0.12.0", convertedRecord.getVersion());
        assertEquals("WifiOtaRecord", convertedRecord.getMessageType());

        final WifiOtaRecordData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(DEVICE_TIME, data.getDeviceTime());
        assertEquals(LATITUDE, data.getLatitude());
        assertEquals(LONGITUDE, data.getLongitude());
        assertEquals(ALTITUDE, data.getAltitude());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertArrayEquals(getBase64RawMessage(), data.getPcapRecord().toByteArray());
        assertEquals(0, data.getFrameType());
        assertEquals(4, data.getFrameSubtype());
    }

    @Test
    public void testBluetoothToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"BluetoothRecord\",\"data\":{\"deviceSerialNumber\":\"ee4d453e4c6f73fa\",\"deviceName\":\"BT Pixel\",\"deviceTime\":\"2021-01-14T12:47:04.76-05:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":184.08124,\"missionId\":\"NS ee4d453e4c6f73fa 20210114-124535\",\"recordNumber\":1,\"accuracy\":40,\"sourceAddress\":\"E1:A1:19:A9:68:B0\",\"destinationAddress\":\"56:14:62:0D:98:01\",\"signalStrength\":-78.0,\"txPower\":8.0,\"technology\":\"LE\",\"supportedTechnologies\":\"DUAL\",\"otaDeviceName\":\"846B2162E22433AFE9\",\"channel\":6,\"addressType\":\"PUBLIC\",\"mfgData\":\"4C001005031C47A031\"}}";

        final BluetoothRecord.Builder recordBuilder = BluetoothRecord.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("BluetoothRecord");

        final BluetoothRecordData.Builder dataBuilder = BluetoothRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("ee4d453e4c6f73fa");
        dataBuilder.setDeviceName("BT Pixel");
        dataBuilder.setDeviceTime("2021-01-14T12:47:04.76-05:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(184.08124f);
        dataBuilder.setMissionId("NS ee4d453e4c6f73fa 20210114-124535");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setSourceAddress("E1:A1:19:A9:68:B0");
        dataBuilder.setDestinationAddress("56:14:62:0D:98:01");
        dataBuilder.setSignalStrength(FloatValue.newBuilder().setValue(-78f).build());
        dataBuilder.setTxPower(FloatValue.newBuilder().setValue(8f).build());
        dataBuilder.setTechnology(Technology.LE);
        dataBuilder.setSupportedTechnologies(SupportedTechnologies.DUAL);
        dataBuilder.setOtaDeviceName("846B2162E22433AFE9");
        dataBuilder.setChannel(Int32Value.newBuilder().setValue(6).build());
        dataBuilder.setAddressType(AddressType.PUBLIC);
        dataBuilder.setMfgData("4C001005031C47A031");

        recordBuilder.setData(dataBuilder);

        final BluetoothRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testBluetoothFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"BluetoothRecord\",\"data\":{\"deviceSerialNumber\":\"ee4d453e4c6f73fa\",\"deviceName\":\"BT Pixel\",\"deviceTime\":\"2021-01-14T12:47:04.76-05:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":184.08124,\"missionId\":\"NS ee4d453e4c6f73fa 20210114-124535\",\"recordNumber\":1,\"accuracy\":40,\"sourceAddress\":\"E1:A1:19:A9:68:B0\",\"destinationAddress\":\"56:14:62:0D:98:01\",\"signalStrength\":-78.0,\"txPower\":8.0,\"technology\":\"LE\",\"supportedTechnologies\":\"DUAL\",\"otaDeviceName\":\"846B2162E22433AFE9\",\"channel\":6,\"addressType\":\"PUBLIC\",\"mfgData\":\"4C001005031C47A031\"}}";

        final BluetoothRecord.Builder builder = BluetoothRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final BluetoothRecord convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("BluetoothRecord", convertedRecord.getMessageType());

        final BluetoothRecordData data = convertedRecord.getData();
        assertEquals("ee4d453e4c6f73fa", data.getDeviceSerialNumber());
        assertEquals("BT Pixel", data.getDeviceName());
        assertEquals("2021-01-14T12:47:04.76-05:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(184.08124f, data.getAltitude());
        assertEquals("NS ee4d453e4c6f73fa 20210114-124535", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals("E1:A1:19:A9:68:B0", data.getSourceAddress());
        assertEquals("56:14:62:0D:98:01", data.getDestinationAddress());
        assertEquals(-78.0, data.getSignalStrength().getValue());
        assertEquals(8.0, data.getTxPower().getValue());
        assertEquals(Technology.LE, data.getTechnology());
        assertEquals(SupportedTechnologies.DUAL, data.getSupportedTechnologies());
        assertEquals("846B2162E22433AFE9", data.getOtaDeviceName());
        assertEquals(6, data.getChannel().getValue());
        assertEquals(AddressType.PUBLIC, data.getAddressType());
        assertEquals("4C001005031C47A031", data.getMfgData());
    }

    @Test
    public void testGnssToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"GnssRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Gnss Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":23,\"deviceModel\":\"Pixel 5\",\"accuracy\":40,\"constellation\":\"GLONASS\",\"spaceVehicleId\":4567,\"carrierFreqHz\":\"120000000\",\"clockOffset\":0.01,\"usedInSolution\":false,\"undulationM\":2.1,\"latitudeStdDevM\":3.1,\"longitudeStdDevM\":2.2,\"altitudeStdDevM\":1.3,\"agcDb\":0.4,\"cn0DbHz\":0.05,\"hdop\":1.1,\"vdop\":2.2}}";

        final GnssRecord.Builder recordBuilder = GnssRecord.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("GnssRecord");

        final GnssRecordData.Builder dataBuilder = GnssRecordData.newBuilder();
        dataBuilder.setDeviceSerialNumber("1234");
        dataBuilder.setDeviceName("Gnss Pixel");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(23);
        dataBuilder.setDeviceModel("Pixel 5");
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setConstellation(Constellation.GLONASS);
        dataBuilder.setSpaceVehicleId(UInt32Value.newBuilder().setValue(4567).build());
        dataBuilder.setCarrierFreqHz(UInt64Value.newBuilder().setValue(120_000_000).build());
        dataBuilder.setClockOffset(DoubleValue.newBuilder().setValue(0.01).build());
        dataBuilder.setUsedInSolution(BoolValue.newBuilder().setValue(false).build());
        dataBuilder.setUndulationM(FloatValue.newBuilder().setValue(2.1f).build());
        dataBuilder.setLatitudeStdDevM(FloatValue.newBuilder().setValue(3.1f).build());
        dataBuilder.setLongitudeStdDevM(FloatValue.newBuilder().setValue(2.2f).build());
        dataBuilder.setAltitudeStdDevM(FloatValue.newBuilder().setValue(1.3f).build());
        dataBuilder.setAgcDb(FloatValue.newBuilder().setValue(0.4f).build());
        dataBuilder.setCn0DbHz(FloatValue.newBuilder().setValue(0.05f).build());
        dataBuilder.setHdop(FloatValue.newBuilder().setValue(1.1f).build());
        dataBuilder.setVdop(FloatValue.newBuilder().setValue(2.2f).build());

        recordBuilder.setData(dataBuilder);

        final GnssRecord record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testGnssFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"GnssRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Gnss Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":23,\"deviceModel\":\"Pixel 5\",\"accuracy\":40,\"constellation\":\"GLONASS\",\"spaceVehicleId\":4567,\"carrierFreqHz\":\"120000000\",\"clockOffset\":0.01,\"usedInSolution\":false,\"undulationM\":2.1,\"latitudeStdDevM\":3.1,\"longitudeStdDevM\":2.2,\"altitudeStdDevM\":1.3,\"agcDb\":0.4,\"cn0DbHz\":0.05,\"hdop\":1.1,\"vdop\":2.2}}";

        final GnssRecord.Builder builder = GnssRecord.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final GnssRecord convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("GnssRecord", convertedRecord.getMessageType());

        final GnssRecordData data = convertedRecord.getData();
        assertEquals("1234", data.getDeviceSerialNumber());
        assertEquals("Gnss Pixel", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(23, data.getGroupNumber());
        assertEquals("Pixel 5", data.getDeviceModel());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(Constellation.GLONASS, data.getConstellation());
        assertEquals(4567, data.getSpaceVehicleId().getValue());
        assertEquals(120_000_000, data.getCarrierFreqHz().getValue());
        assertEquals(0.01, data.getClockOffset().getValue());
        assertFalse(data.getUsedInSolution().getValue());
        assertEquals(2.1, data.getUndulationM().getValue(), FLOAT_TOLERANCE);
        assertEquals(3.1, data.getLatitudeStdDevM().getValue(), FLOAT_TOLERANCE);
        assertEquals(2.2, data.getLongitudeStdDevM().getValue(), FLOAT_TOLERANCE);
        assertEquals(1.3, data.getAltitudeStdDevM().getValue(), FLOAT_TOLERANCE);
        assertEquals(0.4, data.getAgcDb().getValue(), FLOAT_TOLERANCE);
        assertEquals(0.05, data.getCn0DbHz().getValue(), FLOAT_TOLERANCE);
        assertEquals(1.1, data.getHdop().getValue(), FLOAT_TOLERANCE);
        assertEquals(2.2, data.getVdop().getValue(), FLOAT_TOLERANCE);
    }

    @Test
    public void testEnergyDetectionToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"EnergyDetection\",\"data\":{\"deviceSerialNumber\":\"xyz\",\"deviceName\":\"My SDR\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"frequencyHz\":\"162000000\",\"bandwidthHz\":12500,\"signalStrength\":-73.0,\"snr\":19.2,\"timeUp\":\"1996-12-19T16:39:57-08:00\",\"durationSec\":4.2}}";

        final EnergyDetection.Builder recordBuilder = EnergyDetection.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("EnergyDetection");

        final EnergyDetectionData.Builder dataBuilder = EnergyDetectionData.newBuilder();
        dataBuilder.setDeviceSerialNumber("xyz");
        dataBuilder.setDeviceName("My SDR");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setFrequencyHz(162000000);
        dataBuilder.setBandwidthHz(Int32Value.newBuilder().setValue(12500).build());
        dataBuilder.setSignalStrength(-73);
        dataBuilder.setSnr(FloatValue.newBuilder().setValue(19.2f).build());
        dataBuilder.setTimeUp("1996-12-19T16:39:57-08:00");
        dataBuilder.setDurationSec(FloatValue.newBuilder().setValue(4.2f).build());

        recordBuilder.setData(dataBuilder);

        final EnergyDetection record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testEnergyDetectionFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"EnergyDetection\",\"data\":{\"deviceSerialNumber\":\"xyz\",\"deviceName\":\"My SDR\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"frequencyHz\":\"162000000\",\"bandwidthHz\":12500,\"signalStrength\":-73.0,\"snr\":19.2,\"timeUp\":\"1996-12-19T16:39:57-08:00\",\"durationSec\":4.2}}";

        final EnergyDetection.Builder builder = EnergyDetection.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final EnergyDetection convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("EnergyDetection", convertedRecord.getMessageType());

        final EnergyDetectionData data = convertedRecord.getData();
        assertEquals("xyz", data.getDeviceSerialNumber());
        assertEquals("My SDR", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(1, data.getGroupNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(162000000, data.getFrequencyHz());
        assertEquals(12500, data.getBandwidthHz().getValue());
        assertEquals(-73, data.getSignalStrength());
        assertEquals(19.2, data.getSnr().getValue(), FLOAT_TOLERANCE);
        assertEquals("1996-12-19T16:39:57-08:00", data.getTimeUp());
        assertEquals(4.2, data.getDurationSec().getValue(), FLOAT_TOLERANCE);
    }

    @Test
    public void testSignalDetectionToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"SignalDetection\",\"data\":{\"deviceSerialNumber\":\"xyz\",\"deviceName\":\"My SDR\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"frequencyHz\":\"162000000\",\"bandwidthHz\":12500,\"signalStrength\":-73.0,\"snr\":19.2,\"timeUp\":\"1996-12-19T16:39:57-08:00\",\"durationSec\":4.2,\"modulation\":\"4FSK\",\"signalName\":\"DMR\"}}";

        final SignalDetection.Builder recordBuilder = SignalDetection.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("SignalDetection");

        final SignalDetectionData.Builder dataBuilder = SignalDetectionData.newBuilder();
        dataBuilder.setDeviceSerialNumber("xyz");
        dataBuilder.setDeviceName("My SDR");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setGroupNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setFrequencyHz(162000000);
        dataBuilder.setBandwidthHz(Int32Value.newBuilder().setValue(12500).build());
        dataBuilder.setSignalStrength(-73);
        dataBuilder.setSnr(FloatValue.newBuilder().setValue(19.2f).build());
        dataBuilder.setTimeUp("1996-12-19T16:39:57-08:00");
        dataBuilder.setDurationSec(FloatValue.newBuilder().setValue(4.2f).build());
        dataBuilder.setModulation("4FSK");
        dataBuilder.setSignalName("DMR");

        recordBuilder.setData(dataBuilder);

        final SignalDetection record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testSignalDetectionFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"SignalDetection\",\"data\":{\"deviceSerialNumber\":\"xyz\",\"deviceName\":\"My SDR\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"frequencyHz\":\"162000000\",\"bandwidthHz\":12500,\"signalStrength\":-73.0,\"snr\":19.2,\"timeUp\":\"1996-12-19T16:39:57-08:00\",\"durationSec\":4.2,\"modulation\":\"4FSK\",\"signalName\":\"DMR\"}}";

        final SignalDetection.Builder builder = SignalDetection.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final SignalDetection convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("SignalDetection", convertedRecord.getMessageType());

        final SignalDetectionData data = convertedRecord.getData();
        assertEquals("xyz", data.getDeviceSerialNumber());
        assertEquals("My SDR", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(1, data.getGroupNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(162000000, data.getFrequencyHz());
        assertEquals(12500, data.getBandwidthHz().getValue());
        assertEquals(-73, data.getSignalStrength());
        assertEquals(19.2, data.getSnr().getValue(), FLOAT_TOLERANCE);
        assertEquals("1996-12-19T16:39:57-08:00", data.getTimeUp());
        assertEquals(4.2, data.getDurationSec().getValue(), FLOAT_TOLERANCE);
        assertEquals("4FSK", data.getModulation());
        assertEquals("DMR", data.getSignalName());
    }

    @Test
    public void testDeviceStatusToJson() {
        final String expectedJson = "{\"version\":\"0.9.0\",\"messageType\":\"DeviceStatus\",\"data\":{\"deviceSerialNumber\":\"IMEI: 1\",\"deviceName\":\"My Phone\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"batteryLevelPercent\":38,\"deviceModel\":\"SM-G981U1\",\"accuracy\":40,\"error\":{\"errorMessage\":\"The scan stopped unexpectedly\"},\"mdmOverride\":true,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1}}";

        final DeviceStatus.Builder recordBuilder = DeviceStatus.newBuilder();
        recordBuilder.setVersion("0.9.0");
        recordBuilder.setMessageType("DeviceStatus");

        final DeviceStatusData.Builder dataBuilder = DeviceStatusData.newBuilder();
        dataBuilder.setDeviceSerialNumber("IMEI: 1");
        dataBuilder.setDeviceName("My Phone");
        dataBuilder.setDeviceTime("1996-12-19T16:39:57-08:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setRecordNumber(1);
        dataBuilder.setDeviceModel("SM-G981U1");
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setBatteryLevelPercent(Int32Value.newBuilder().setValue(38).build());
        dataBuilder.setError(Error.newBuilder().setErrorMessage("The scan stopped unexpectedly").build());
        dataBuilder.setMdmOverride(BoolValue.newBuilder().setValue(true).build());

        recordBuilder.setData(dataBuilder);

        final DeviceStatus record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testDeviceStatusFromJson() {
        final String inputJson = "{\"version\":\"0.9.0\",\"messageType\":\"DeviceStatus\",\"data\":{\"deviceSerialNumber\":\"IMEI: 1\",\"deviceName\":\"My Phone\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"deviceModel\":\"SM-G981U1\",\"accuracy\":40,\"batteryLevelPercent\":38,\"error\":{\"errorMessage\":\"The scan stopped unexpectedly\"},\"mdmOverride\":false}}";

        final DeviceStatus.Builder builder = DeviceStatus.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final DeviceStatus convertedRecord = builder.build();

        assertEquals("0.9.0", convertedRecord.getVersion());
        assertEquals("DeviceStatus", convertedRecord.getMessageType());

        final DeviceStatusData data = convertedRecord.getData();
        assertEquals("IMEI: 1", data.getDeviceSerialNumber());
        assertEquals("My Phone", data.getDeviceName());
        assertEquals("1996-12-19T16:39:57-08:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals("SM-G981U1", data.getDeviceModel());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(38, data.getBatteryLevelPercent().getValue());
        assertEquals("The scan stopped unexpectedly", data.getError().getErrorMessage());
        assertFalse(data.getMdmOverride().getValue());
    }

    @Test
    public void testPhoneStateToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"PhoneState\",\"data\":{\"deviceSerialNumber\":\"ee4d453e4c6f73fa\",\"deviceName\":\"pixel3a\"," +
                "\"deviceTime\":\"2021-06-10T08:57:41.249-04:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"simState\":\"READY\",\"simOperator\":\"311480\"," +
                "\"networkRegistrationInfo\":" +
                "[{\"domain\":\"CS\",\"accessNetworkTechnology\":\"LTE\",\"roaming\":false,\"rejectCause\":0,\"cellIdentityLte\":{\"mcc\":311,\"mnc\":480,\"tac\":40198,\"eci\":116995606,\"earfcn\":66586,\"pci\":250,\"plmn\":\"311-480\"}}," +
                "{\"domain\":\"PS\",\"accessNetworkTechnology\":\"LTE\",\"roaming\":false,\"rejectCause\":0,\"cellIdentityLte\":{\"mcc\":311,\"mnc\":480,\"tac\":40198,\"eci\":116995606,\"earfcn\":66586,\"pci\":250,\"plmn\":\"311-480\"}}]," +
                "\"accuracy\":40}}";

        final PhoneState.Builder recordBuilder = PhoneState.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("PhoneState");

        final PhoneStateData.Builder dataBuilder = PhoneStateData.newBuilder();
        dataBuilder.setDeviceSerialNumber("ee4d453e4c6f73fa");
        dataBuilder.setDeviceName("pixel3a");
        dataBuilder.setDeviceTime("2021-06-10T08:57:41.249-04:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setSimState(SimState.READY);
        dataBuilder.setSimOperator("311480");

        final NetworkRegistrationInfo.Builder infoBuilder0 = NetworkRegistrationInfo.newBuilder();
        infoBuilder0.setDomain(Domain.CS);
        infoBuilder0.setAccessNetworkTechnology(NetworkType.LTE);
        infoBuilder0.setRoaming(BoolValue.newBuilder().setValue(false).build());
        infoBuilder0.setRejectCause(Int32Value.newBuilder().setValue(0).build());

        final CellIdentityLte.Builder cellBuilder0 = CellIdentityLte.newBuilder();
        cellBuilder0.setMcc(Int32Value.newBuilder().setValue(311).build());
        cellBuilder0.setMnc(Int32Value.newBuilder().setValue(480).build());
        cellBuilder0.setTac(Int32Value.newBuilder().setValue(40198).build());
        cellBuilder0.setEci(Int32Value.newBuilder().setValue(116995606).build());
        cellBuilder0.setEarfcn(Int32Value.newBuilder().setValue(66586).build());
        cellBuilder0.setPci(Int32Value.newBuilder().setValue(250).build());
        cellBuilder0.setPlmn(StringValue.of("311-480"));
        infoBuilder0.setCellIdentityLte(cellBuilder0);

        dataBuilder.addNetworkRegistrationInfo(infoBuilder0);

        final NetworkRegistrationInfo.Builder infoBuilder1 = NetworkRegistrationInfo.newBuilder();
        infoBuilder1.setDomain(Domain.PS);
        infoBuilder1.setAccessNetworkTechnology(NetworkType.LTE);
        infoBuilder1.setRoaming(BoolValue.newBuilder().setValue(false).build());
        infoBuilder1.setRejectCause(Int32Value.newBuilder().setValue(0).build());

        final CellIdentityLte.Builder cellBuilder1 = CellIdentityLte.newBuilder();
        cellBuilder1.setMcc(Int32Value.newBuilder().setValue(311).build());
        cellBuilder1.setMnc(Int32Value.newBuilder().setValue(480).build());
        cellBuilder1.setTac(Int32Value.newBuilder().setValue(40198).build());
        cellBuilder1.setEci(Int32Value.newBuilder().setValue(116995606).build());
        cellBuilder1.setEarfcn(Int32Value.newBuilder().setValue(66586).build());
        cellBuilder1.setPci(Int32Value.newBuilder().setValue(250).build());
        cellBuilder1.setPlmn(StringValue.of("311-480"));
        infoBuilder1.setCellIdentityLte(cellBuilder1);

        dataBuilder.addNetworkRegistrationInfo(infoBuilder1);

        dataBuilder.setAccuracy(ACCURACY);

        recordBuilder.setData(dataBuilder);

        final PhoneState record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testPhoneStateFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"PhoneState\",\"data\":{\"deviceSerialNumber\":\"ee4d453e4c6f73fa\",\"deviceName\":\"pixel3a\"," +
                "\"deviceTime\":\"2021-06-10T08:57:41.249-04:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"simState\":\"READY\",\"simOperator\":\"311480\"," +
                "\"networkRegistrationInfo\":" +
                "[{\"domain\":\"CS\",\"accessNetworkTechnology\":\"LTE\",\"roaming\":false,\"rejectCause\":0,\"cellIdentityLte\":{\"mcc\":311,\"mnc\":480,\"tac\":40198,\"eci\":116995606,\"earfcn\":66586,\"pci\":250,\"plmn\":\"311-480\"}}," +
                "{\"domain\":\"PS\",\"accessNetworkTechnology\":\"LTE\",\"roaming\":false,\"rejectCause\":0,\"cellIdentityLte\":{\"mcc\":311,\"mnc\":480,\"tac\":40198,\"eci\":116995606,\"earfcn\":66586,\"pci\":250,\"plmn\":\"311-480\"}}]," +
                "\"accuracy\":40,\"slot\":3,\"nonTerrestrialNetwork\":false}}";

        final PhoneState.Builder builder = PhoneState.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final PhoneState convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("PhoneState", convertedRecord.getMessageType());

        final PhoneStateData data = convertedRecord.getData();
        assertEquals("ee4d453e4c6f73fa", data.getDeviceSerialNumber());
        assertEquals("pixel3a", data.getDeviceName());
        assertEquals("2021-06-10T08:57:41.249-04:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("READY", data.getSimState().toString());
        assertEquals("311480", data.getSimOperator());

        final NetworkRegistrationInfo info0 = data.getNetworkRegistrationInfo(0);
        assertEquals("CS", info0.getDomain().toString());
        assertEquals("LTE", info0.getAccessNetworkTechnology().toString());
        assertFalse(info0.getRoaming().getValue());
        assertEquals(0, info0.getRejectCause().getValue());
        final CellIdentityLte cellIdentityLte0 = info0.getCellIdentityLte();
        assertEquals(311, cellIdentityLte0.getMcc().getValue());
        assertEquals(480, cellIdentityLte0.getMnc().getValue());
        assertEquals("311-480", cellIdentityLte0.getPlmn().getValue());
        assertEquals(40198, cellIdentityLte0.getTac().getValue());
        assertEquals(116995606, cellIdentityLte0.getEci().getValue());
        assertEquals(66586, cellIdentityLte0.getEarfcn().getValue());
        assertEquals(250, cellIdentityLte0.getPci().getValue());

        final NetworkRegistrationInfo info1 = data.getNetworkRegistrationInfo(1);
        assertEquals("PS", info1.getDomain().toString());
        assertEquals("LTE", info1.getAccessNetworkTechnology().toString());
        assertFalse(info1.getRoaming().getValue());
        assertEquals(0, info1.getRejectCause().getValue());
        final CellIdentityLte cellIdentityLte1 = info1.getCellIdentityLte();
        assertEquals(311, cellIdentityLte1.getMcc().getValue());
        assertEquals(480, cellIdentityLte1.getMnc().getValue());
        assertEquals("311-480", cellIdentityLte1.getPlmn().getValue());
        assertEquals(40198, cellIdentityLte1.getTac().getValue());
        assertEquals(116995606, cellIdentityLte1.getEci().getValue());
        assertEquals(66586, cellIdentityLte1.getEarfcn().getValue());
        assertEquals(250, cellIdentityLte1.getPci().getValue());

        assertEquals(3, data.getSlot().getValue());
        assertFalse(data.getNonTerrestrialNetwork().getValue());
        assertEquals(ACCURACY, data.getAccuracy());
    }


    @Test
    public void testGsmSignalingToJson() {
        final String expectedJson = getGsmSignalingJson();

        final GsmSignaling.Builder recordBuilder = GsmSignaling.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("GsmSignaling");

        final GsmSignalingData.Builder dataBuilder = GsmSignalingData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setLatitude(LATITUDE);
        dataBuilder.setLongitude(LONGITUDE);
        dataBuilder.setAltitude(ALTITUDE);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setChannelType(GsmSignalingChannelType.BCCH);
        dataBuilder.setPcapRecord(getSampleByteString());

        recordBuilder.setData(dataBuilder.build());

        GsmSignaling record = recordBuilder.build();
        assertJsonEquals(expectedJson, record);
    }

    @Test
    public void testGsmSignalingFromJson() {
        final String inputJson = getGsmSignalingJson();

        final GsmSignaling.Builder builder = GsmSignaling.newBuilder();
        assertJsonMerge(inputJson, builder);

        final GsmSignaling convertedRecord = builder.build();
        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("GsmSignaling", convertedRecord.getMessageType());

        final GsmSignalingData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(LATITUDE, data.getLatitude());
        assertEquals(LONGITUDE, data.getLongitude());
        assertEquals(ALTITUDE, data.getAltitude());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(GsmSignalingChannelType.BCCH, data.getChannelType());
        assertArrayEquals(getBase64RawMessage(), data.getPcapRecord().toByteArray());
    }

    @Test
    public void testUmtsNasToJson() {
        final String expectedJson = getUmtsNasJson();

        final UmtsNas.Builder recordBuilder = UmtsNas.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("UmtsNas");

        final UmtsNasData.Builder dataBuilder = UmtsNasData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setLatitude(LATITUDE);
        dataBuilder.setLongitude(LONGITUDE);
        dataBuilder.setAltitude(ALTITUDE);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setPcapRecord(getSampleByteString());

        recordBuilder.setData(dataBuilder);

        UmtsNas record = recordBuilder.build();

        assertJsonEquals(expectedJson, record);
    }

    @Test
    public void testUmtsNasFromJson() {
        final String inputJson = getUmtsNasJson();

        final UmtsNas.Builder builder = UmtsNas.newBuilder();
        assertJsonMerge(inputJson, builder);

        final UmtsNas convertedRecord = builder.build();
        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("UmtsNas", convertedRecord.getMessageType());

        final UmtsNasData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(LATITUDE, data.getLatitude());
        assertEquals(LONGITUDE, data.getLongitude());
        assertEquals(ALTITUDE, data.getAltitude());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(ACCURACY, data.getAccuracy());
        assertArrayEquals(getBase64RawMessage(), data.getPcapRecord().toByteArray());
    }

    @Test
    public void testWcdmaRrcToJson() {
        final String expectedJson = getWcdmaRrcJson();

        final WcdmaRrc.Builder recordBuilder = WcdmaRrc.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("WcdmaRrc");

        final WcdmaRrcData.Builder dataBuilder = WcdmaRrcData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setLatitude(LATITUDE);
        dataBuilder.setLongitude(LONGITUDE);
        dataBuilder.setAltitude(ALTITUDE);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setChannelType(WcdmaRrcChannelType.BCCH_BCH);
        dataBuilder.setPcapRecord(getSampleByteString());

        recordBuilder.setData(dataBuilder.build());

        WcdmaRrc record = recordBuilder.build();
        assertJsonEquals(expectedJson, record);
    }

    @Test
    public void testWcdmaRrcFromJson() {
        final String inputJson = getWcdmaRrcJson();

        final WcdmaRrc.Builder builder = WcdmaRrc.newBuilder();
        assertJsonMerge(inputJson, builder);

        final WcdmaRrc convertedRecord = builder.build();
        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("WcdmaRrc", convertedRecord.getMessageType());

        final WcdmaRrcData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(LATITUDE, data.getLatitude());
        assertEquals(LONGITUDE, data.getLongitude());
        assertEquals(ALTITUDE, data.getAltitude());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(WcdmaRrcChannelType.BCCH_BCH, data.getChannelType());
        assertArrayEquals(getBase64RawMessage(), data.getPcapRecord().toByteArray());
    }

    @Test
    public void testLteRrcToJson() {
        final String expectedJson = "{\"version\":\"0.7.0\",\"messageType\":\"LteRrc\",\"data\":{\"deviceSerialNumber\":\"Device 5\",\"deviceName\":\"My Phone\",\"deviceTime\":\"2020-12-17T16:21:42.982-05:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"accuracy\":40,\"channelType\":\"BCCH_BCH\",\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\"}}";

        final LteRrc.Builder recordBuilder = LteRrc.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("LteRrc");

        final LteRrcData.Builder dataBuilder = LteRrcData.newBuilder();
        dataBuilder.setDeviceSerialNumber("Device 5");
        dataBuilder.setDeviceName("My Phone");
        dataBuilder.setDeviceTime("2020-12-17T16:21:42.982-05:00");
        dataBuilder.setLatitude(51.470334);
        dataBuilder.setLongitude(-0.486594);
        dataBuilder.setAltitude(13.3f);
        dataBuilder.setMissionId("Survey1 20200724-154325");
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setChannelType(LteRrcChannelType.BCCH_BCH);
        dataBuilder.setPcapRecord(ByteString.copyFrom(new byte[]{(byte) 0x14, (byte) 0x0e, (byte) 0x30, (byte) 0x00, (byte) 0xed, (byte) 0x01, (byte) 0x6b, (byte) 0x03, (byte) 0x00, (byte) 0x00, (byte) 0x59, (byte) 0x39, (byte) 0x05, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x09, (byte) 0x00, (byte) 0x40, (byte) 0x01, (byte) 0x7c, (byte) 0x6b, (byte) 0x5f, (byte) 0x91, (byte) 0x20, (byte) 0x00, (byte) 0x00}));

        recordBuilder.setData(dataBuilder);

        final LteRrc record = recordBuilder.build();

        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    @Test
    public void testLteRrcFromJson() {
        final String inputJson = "{\"version\":\"0.7.0\",\"messageType\":\"LteRrc\",\"data\":{\"deviceSerialNumber\":\"Device 1\",\"deviceName\":\"My Phone\",\"deviceTime\":\"2020-12-17T16:21:42.982-05:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"accuracy\":40,\"channelType\":\"BCCH_BCH\",\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\"}}";

        final LteRrc.Builder builder = LteRrc.newBuilder();
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }

        final LteRrc convertedRecord = builder.build();

        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("LteRrc", convertedRecord.getMessageType());

        final LteRrcData data = convertedRecord.getData();
        assertEquals("Device 1", data.getDeviceSerialNumber());
        assertEquals("My Phone", data.getDeviceName());
        assertEquals("2020-12-17T16:21:42.982-05:00", data.getDeviceTime());
        assertEquals(51.470334, data.getLatitude());
        assertEquals(-0.486594, data.getLongitude());
        assertEquals(13.3f, data.getAltitude());
        assertEquals("Survey1 20200724-154325", data.getMissionId());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(LteRrcChannelType.BCCH_BCH, data.getChannelType());
        assertArrayEquals(Base64.getDecoder().decode("FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA=="), data.getPcapRecord().toByteArray());
    }

    @Test
    public void testLteNasToJson() {
        final String expectedJson = getLteNasJson();

        final LteNas.Builder recordBuilder = LteNas.newBuilder();
        recordBuilder.setVersion("0.7.0");
        recordBuilder.setMessageType("LteNas");

        final LteNasData.Builder dataBuilder = LteNasData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setLatitude(LATITUDE);
        dataBuilder.setLongitude(LONGITUDE);
        dataBuilder.setAltitude(ALTITUDE);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setChannelType(LteNasChannelType.PLAIN);
        dataBuilder.setPcapRecord(getSampleByteString());

        recordBuilder.setData(dataBuilder.build());

        LteNas record = recordBuilder.build();
        assertJsonEquals(expectedJson, record);
    }

    @Test
    public void testLteNasFromJson() {
        final String inputJson = getLteNasJson();

        final LteNas.Builder builder = LteNas.newBuilder();
        assertJsonMerge(inputJson, builder);

        final LteNas convertedRecord = builder.build();
        assertEquals("0.7.0", convertedRecord.getVersion());
        assertEquals("LteNas", convertedRecord.getMessageType());

        final LteNasData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(LATITUDE, data.getLatitude());
        assertEquals(LONGITUDE, data.getLongitude());
        assertEquals(ALTITUDE, data.getAltitude());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(LteNasChannelType.PLAIN, data.getChannelType());
        assertArrayEquals(getBase64RawMessage(), data.getPcapRecord().toByteArray());
    }

    /**
     * Convenience method for asserting that a json string matches the stringified version of a protobuf message AND
     * the protobuf -> string conversion occurs without exception
     *
     * @param expectedJson The JSON string whose contents we expect to match the contents of the protobuf message
     * @param record       The protobuf message that will be stringified.
     */
    private void assertJsonEquals(String expectedJson, MessageOrBuilder record) {
        try {
            final String recordJson = jsonFormatter.print(record);
            assertEquals(expectedJson, recordJson);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a protobuf object to a JSON string.", e);
        }
    }

    /**
     * Convenience method for asserting a successful merge, one without any exceptions, from JSON into protobuf message.
     * Helpful in those "...fromJson" tests
     *
     * @param inputJson The JSON string that will be parsed into a protobuf message
     * @param builder   The protobuf builder that will have its contents set by inputJson
     */
    private void assertJsonMerge(String inputJson, Message.Builder builder) {
        try {
            jsonParser.merge(inputJson, builder);
        } catch (InvalidProtocolBufferException e) {
            Assertions.fail("Could not convert a JSON string to a protobuf object", e);
        }
    }

    @Test
    public void testWatchlistMatchToJson() {
        final String expectedJson = "{\"version\":\"2.4.0\",\"messageType\":\"WatchlistMatch\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":40,\"locationAge\":5000,\"speed\":1.5,\"entryUuid\":\"a1b2c3d4\",\"label\":\"Rogue AP\",\"matchType\":\"EXACT\",\"matchedField\":\"BSSID\",\"ssid\":\"My Wi-Fi Network\",\"bssid\":\"68:7f:74:b0:14:98\",\"signalStrength\":-58.5}}";

        final WatchlistMatch.Builder recordBuilder = WatchlistMatch.newBuilder();
        recordBuilder.setVersion("2.4.0");
        recordBuilder.setMessageType("WatchlistMatch");

        final WatchlistMatchData.Builder dataBuilder = WatchlistMatchData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setLatitude(LATITUDE);
        dataBuilder.setLongitude(LONGITUDE);
        dataBuilder.setAltitude(ALTITUDE);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setRecordNumber(1);
        dataBuilder.setAccuracy(ACCURACY);
        dataBuilder.setLocationAge(5000);
        dataBuilder.setSpeed(1.5f);
        dataBuilder.setEntryUuid("a1b2c3d4");
        dataBuilder.setLabel("Rogue AP");
        dataBuilder.setMatchType(WatchlistMatchType.EXACT);
        dataBuilder.setMatchedField(WatchlistMatchField.BSSID);
        dataBuilder.setSsid("My Wi-Fi Network");
        dataBuilder.setBssid("68:7f:74:b0:14:98");
        dataBuilder.setSignalStrength(getFloatValue(-58.5f));

        recordBuilder.setData(dataBuilder);

        assertJsonEquals(expectedJson, recordBuilder.build());
    }

    @Test
    public void testWatchlistMatchFromJson() {
        final String inputJson = "{\"version\":\"2.4.0\",\"messageType\":\"WatchlistMatch\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"accuracy\":40,\"locationAge\":5000,\"speed\":1.5,\"entryUuid\":\"a1b2c3d4\",\"label\":\"Rogue AP\",\"matchType\":\"EXACT\",\"matchedField\":\"BSSID\",\"ssid\":\"My Wi-Fi Network\",\"bssid\":\"68:7f:74:b0:14:98\",\"signalStrength\":-58.5}}";

        final WatchlistMatch.Builder builder = WatchlistMatch.newBuilder();
        assertJsonMerge(inputJson, builder);

        final WatchlistMatch convertedRecord = builder.build();
        assertEquals("2.4.0", convertedRecord.getVersion());
        assertEquals("WatchlistMatch", convertedRecord.getMessageType());

        final WatchlistMatchData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(DEVICE_TIME, data.getDeviceTime());
        assertEquals(LATITUDE, data.getLatitude());
        assertEquals(LONGITUDE, data.getLongitude());
        assertEquals(ALTITUDE, data.getAltitude());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(1, data.getRecordNumber());
        assertEquals(ACCURACY, data.getAccuracy());
        assertEquals(5000, data.getLocationAge());
        assertEquals(1.5f, data.getSpeed());
        assertEquals("a1b2c3d4", data.getEntryUuid());
        assertEquals("Rogue AP", data.getLabel());
        assertEquals(WatchlistMatchType.EXACT, data.getMatchType());
        assertEquals(WatchlistMatchField.BSSID, data.getMatchedField());
        assertEquals("My Wi-Fi Network", data.getSsid());
        assertEquals("68:7f:74:b0:14:98", data.getBssid());
        assertEquals(-58.5f, data.getSignalStrength().getValue());
    }

    @Test
    public void testWatchlistEntryUpdateToJson() {
        final String expectedJson = "{\"version\":\"2.4.0\",\"messageType\":\"WatchlistEntryUpdate\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"missionId\":\"Survey1 20200724-154325\",\"messageSequence\":\"42\",\"changeType\":\"SNAPSHOT\",\"entries\":[{\"entryUuid\":\"a1b2c3d4\",\"label\":\"Rogue AP\",\"ssid\":\"My Wi-Fi Network\",\"bssid\":\"68:7f:74:b0:14:98\",\"matchType\":\"EXACT\",\"enabled\":true,\"cooldownSeconds\":900,\"createdAt\":\"1996-12-19T16:39:57-08:00\",\"updatedAt\":\"1996-12-19T16:39:57-08:00\"}]}}";

        final WatchlistEntryUpdate.Builder recordBuilder = WatchlistEntryUpdate.newBuilder();
        recordBuilder.setVersion("2.4.0");
        recordBuilder.setMessageType("WatchlistEntryUpdate");

        final WatchlistEntryUpdateData.Builder dataBuilder = WatchlistEntryUpdateData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setMissionId(MISSION_ID);
        dataBuilder.setMessageSequence(42);
        dataBuilder.setChangeType(WatchlistChangeType.SNAPSHOT);

        final WatchlistEntry.Builder entryBuilder = WatchlistEntry.newBuilder();
        entryBuilder.setEntryUuid("a1b2c3d4");
        entryBuilder.setLabel("Rogue AP");
        entryBuilder.setSsid(StringValue.of("My Wi-Fi Network"));
        entryBuilder.setBssid(StringValue.of("68:7f:74:b0:14:98"));
        entryBuilder.setMatchType(WatchlistMatchType.EXACT);
        entryBuilder.setEnabled(BoolValue.of(true));
        entryBuilder.setCooldownSeconds(900);
        entryBuilder.setCreatedAt(DEVICE_TIME);
        entryBuilder.setUpdatedAt(DEVICE_TIME);
        dataBuilder.addEntries(entryBuilder);

        recordBuilder.setData(dataBuilder);

        assertJsonEquals(expectedJson, recordBuilder.build());
    }

    @Test
    public void testWatchlistEntryUpdateFromJson() {
        final String inputJson = "{\"version\":\"2.4.0\",\"messageType\":\"WatchlistEntryUpdate\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"missionId\":\"Survey1 20200724-154325\",\"messageSequence\":\"42\",\"changeType\":\"SNAPSHOT\",\"entries\":[{\"entryUuid\":\"a1b2c3d4\",\"label\":\"Rogue AP\",\"ssid\":\"My Wi-Fi Network\",\"bssid\":\"68:7f:74:b0:14:98\",\"matchType\":\"EXACT\",\"enabled\":true,\"cooldownSeconds\":900,\"createdAt\":\"1996-12-19T16:39:57-08:00\",\"updatedAt\":\"1996-12-19T16:39:57-08:00\"}]}}";

        final WatchlistEntryUpdate.Builder builder = WatchlistEntryUpdate.newBuilder();
        assertJsonMerge(inputJson, builder);

        final WatchlistEntryUpdate convertedRecord = builder.build();
        assertEquals("2.4.0", convertedRecord.getVersion());
        assertEquals("WatchlistEntryUpdate", convertedRecord.getMessageType());

        final WatchlistEntryUpdateData data = convertedRecord.getData();
        assertEquals(DEVICE_SERIAL, data.getDeviceSerialNumber());
        assertEquals(DEVICE_NAME, data.getDeviceName());
        assertEquals(DEVICE_TIME, data.getDeviceTime());
        assertEquals(MISSION_ID, data.getMissionId());
        assertEquals(42, data.getMessageSequence());
        assertEquals(WatchlistChangeType.SNAPSHOT, data.getChangeType());
        assertEquals(1, data.getEntriesCount());

        final WatchlistEntry entry = data.getEntries(0);
        assertEquals("a1b2c3d4", entry.getEntryUuid());
        assertEquals("Rogue AP", entry.getLabel());
        assertEquals("My Wi-Fi Network", entry.getSsid().getValue());
        assertEquals("68:7f:74:b0:14:98", entry.getBssid().getValue());
        assertEquals(WatchlistMatchType.EXACT, entry.getMatchType());
        assertTrue(entry.getEnabled().getValue());
        assertEquals(900, entry.getCooldownSeconds());
        assertEquals(DEVICE_TIME, entry.getCreatedAt());
        assertEquals(DEVICE_TIME, entry.getUpdatedAt());
    }

    @Test
    public void testWatchlistEntryUpdateDisabledEntryToJson() {
        // Pins the wire shape of a disabled, SSID-only entry: the BoolValue wrapper keeps "enabled":false on the
        // wire, while the unset bssid and default-valued cooldownSeconds are omitted per the protobuf JSON mapping.
        final String expectedJson = "{\"version\":\"2.4.0\",\"messageType\":\"WatchlistEntryUpdate\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"messageSequence\":\"43\",\"changeType\":\"SNAPSHOT\",\"entries\":[{\"entryUuid\":\"a1b2c3d4\",\"label\":\"Rogue AP\",\"ssid\":\"My Wi-Fi Network\",\"matchType\":\"EXACT\",\"enabled\":false,\"createdAt\":\"1996-12-19T16:39:57-08:00\",\"updatedAt\":\"1996-12-19T16:39:57-08:00\"}]}}";

        final WatchlistEntryUpdate.Builder recordBuilder = WatchlistEntryUpdate.newBuilder();
        recordBuilder.setVersion("2.4.0");
        recordBuilder.setMessageType("WatchlistEntryUpdate");

        final WatchlistEntryUpdateData.Builder dataBuilder = WatchlistEntryUpdateData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setMessageSequence(43);
        dataBuilder.setChangeType(WatchlistChangeType.SNAPSHOT);

        final WatchlistEntry.Builder entryBuilder = WatchlistEntry.newBuilder();
        entryBuilder.setEntryUuid("a1b2c3d4");
        entryBuilder.setLabel("Rogue AP");
        entryBuilder.setSsid(StringValue.of("My Wi-Fi Network"));
        entryBuilder.setMatchType(WatchlistMatchType.EXACT);
        entryBuilder.setEnabled(BoolValue.of(false));
        entryBuilder.setCreatedAt(DEVICE_TIME);
        entryBuilder.setUpdatedAt(DEVICE_TIME);
        dataBuilder.addEntries(entryBuilder);

        recordBuilder.setData(dataBuilder);

        assertJsonEquals(expectedJson, recordBuilder.build());
    }

    @Test
    public void testWatchlistEntryUpdateDisabledEntryFromJson() {
        // A merge of the disabled, SSID-only entry shape: an absent bssid must stay unset rather than defaulting.
        final String inputJson = "{\"version\":\"2.4.0\",\"messageType\":\"WatchlistEntryUpdate\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"messageSequence\":\"43\",\"changeType\":\"SNAPSHOT\",\"entries\":[{\"entryUuid\":\"a1b2c3d4\",\"label\":\"Rogue AP\",\"ssid\":\"My Wi-Fi Network\",\"matchType\":\"EXACT\",\"enabled\":false}]}}";

        final WatchlistEntryUpdate.Builder builder = WatchlistEntryUpdate.newBuilder();
        assertJsonMerge(inputJson, builder);

        final WatchlistEntry entry = builder.getData().getEntries(0);
        assertTrue(entry.hasSsid());
        assertFalse(entry.hasBssid());
        assertTrue(entry.hasEnabled());
        assertFalse(entry.getEnabled().getValue());
        assertEquals(0, entry.getCooldownSeconds());
    }

    @Test
    public void testWatchlistEntryUpdateEmptySnapshot() {
        // A cleared watchlist is a SNAPSHOT with no entries; the empty repeated field is omitted from the JSON
        // entirely, so consumers must treat an absent entries field as an empty list.
        final String expectedJson = "{\"version\":\"2.4.0\",\"messageType\":\"WatchlistEntryUpdate\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"messageSequence\":\"44\",\"changeType\":\"SNAPSHOT\"}}";

        final WatchlistEntryUpdate.Builder recordBuilder = WatchlistEntryUpdate.newBuilder();
        recordBuilder.setVersion("2.4.0");
        recordBuilder.setMessageType("WatchlistEntryUpdate");

        final WatchlistEntryUpdateData.Builder dataBuilder = WatchlistEntryUpdateData.newBuilder();
        dataBuilder.setDeviceSerialNumber(DEVICE_SERIAL);
        dataBuilder.setDeviceName(DEVICE_NAME);
        dataBuilder.setDeviceTime(DEVICE_TIME);
        dataBuilder.setMessageSequence(44);
        dataBuilder.setChangeType(WatchlistChangeType.SNAPSHOT);
        recordBuilder.setData(dataBuilder);

        assertJsonEquals(expectedJson, recordBuilder.build());

        final WatchlistEntryUpdate.Builder mergeBuilder = WatchlistEntryUpdate.newBuilder();
        assertJsonMerge(expectedJson, mergeBuilder);
        assertEquals(0, mergeBuilder.getData().getEntriesCount());
    }

    private ByteString getSampleByteString() {
        return (ByteString.copyFrom(new byte[]{(byte) 0x14, (byte) 0x0e, (byte) 0x30, (byte) 0x00, (byte) 0xed, (byte) 0x01, (byte) 0x6b, (byte) 0x03, (byte) 0x00, (byte) 0x00, (byte) 0x59, (byte) 0x39, (byte) 0x05, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x09, (byte) 0x00, (byte) 0x40, (byte) 0x01, (byte) 0x7c, (byte) 0x6b, (byte) 0x5f, (byte) 0x91, (byte) 0x20, (byte) 0x00, (byte) 0x00}));
    }

    private byte[] getBase64RawMessage() {
        return Base64.getDecoder().decode(RAW_MESSAGE);
    }

    // the following json strings are from network_survey_messaging.yaml
    private String getGsmSignalingJson() {
        return "{\"version\":\"0.7.0\",\"messageType\":\"GsmSignaling\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"accuracy\":40,\"channelType\":\"BCCH\",\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\"}}";
    }

    private String getNrJson() {
        return "{\"version\":\"0.7.0\",\"messageType\":\"NrRecord\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"recordNumber\":1,\"groupNumber\":1,\"accuracy\":40,\"mcc\":311,\"mnc\":480,\"tac\":52803,\"nci\":\"52824577\",\"narfcn\":5230,\"pci\":234,\"ssRsrp\":-107.1,\"ssRsrq\":-11.5,\"ssSinr\":14.5,\"csiRsrp\":-107.1,\"csiRsrq\":-11.5,\"csiSinr\":14.5,\"ta\":14,\"servingCell\":true,\"provider\":\"Verizon\",\"plmn\":\"311-480\"}}";
    }

    private String getUmtsNasJson() {
        return "{\"version\":\"0.7.0\",\"messageType\":\"UmtsNas\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"accuracy\":40,\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\"}}";
    }

    private String getWcdmaRrcJson() {
        return "{\"version\":\"0.7.0\",\"messageType\":\"WcdmaRrc\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"accuracy\":40,\"channelType\":\"BCCH_BCH\",\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\"}}";
    }

    private String getLteNasJson() {
        return "{\"version\":\"0.7.0\",\"messageType\":\"LteNas\",\"data\":{\"deviceSerialNumber\":\"1234\",\"deviceName\":\"Craxiom Pixel\",\"deviceTime\":\"1996-12-19T16:39:57-08:00\",\"latitude\":51.470334,\"longitude\":-0.486594,\"altitude\":13.3,\"missionId\":\"Survey1 20200724-154325\",\"accuracy\":40,\"channelType\":\"PLAIN\",\"pcapRecord\":\"FA4wAO0BawMAAFk5BQAAAAAJAEABfGtfkSAAAA==\"}}";
    }

    private Int32Value getInt32(int num) {
        return Int32Value.newBuilder().setValue(num).build();
    }

    private FloatValue getFloatValue(float num) {
        return FloatValue.newBuilder().setValue(num).build();
    }
}
