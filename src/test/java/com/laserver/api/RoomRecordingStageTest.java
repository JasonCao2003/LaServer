package com.laserver.api;

import com.laserver.api.config.LaServerProperties;
import com.laserver.api.dto.recording.RecordingCreateRequest;
import com.laserver.api.dto.recording.RecordingGetRequest;
import com.laserver.api.dto.recording.RecordingUpdateRequest;
import com.laserver.api.dto.room.SetJoinableRequest;
import com.laserver.api.dto.stage.StageGetRequest;
import com.laserver.api.dto.stage.StageSetRequest;
import com.laserver.api.service.GameServerService;
import com.laserver.api.service.ServerAssignmentService;
import com.laserver.api.service.UserOnlineStatusService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.impl.AccountRoomServiceImpl;
import com.laserver.api.service.impl.RecordingServiceImpl;
import com.laserver.api.service.impl.ReservationServiceImpl;
import com.laserver.api.service.impl.StageServiceImpl;
import com.laserver.api.util.ConfigFileReader;
import com.laserver.api.util.RecordingStore;
import com.laserver.api.util.SocialFeedExtraStore;
import com.laserver.api.util.StageStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class RoomRecordingStageTest {

    @TempDir
    Path tempDir;

    @Mock
    private UserService userService;
    @Mock
    private GameServerService gameServerService;
    @Mock
    private ServerAssignmentService serverAssignmentService;
    @Mock
    private UserOnlineStatusService userOnlineStatusService;

    private LaServerProperties propsWithTempConfigDir() {
        LaServerProperties props = new LaServerProperties();
        props.setConfigDir(tempDir.resolve("config").toString());
        return props;
    }

    @Test
    void recordingV1AndV2AndRangeDownload() {
        LaServerProperties props = propsWithTempConfigDir();
        RecordingServiceImpl svc = new RecordingServiceImpl(
                new RecordingStore(props),
                new SocialFeedExtraStore(props)
        );

        RecordingCreateRequest createV2 = new RecordingCreateRequest();
        createV2.setUser("u1");
        createV2.setLevelId("CandleSpace");
        createV2.setRecordingData(Map.of("ver", 1, "chet", 10));

        Map<String, Object> cResp = svc.recordingV2Create(createV2, "http://localhost:8443");
        assertEquals("OK", cResp.get("status"));
        String rid = (String) cResp.get("recording_id");
        assertNotNull(rid);

        RecordingUpdateRequest upd = new RecordingUpdateRequest();
        upd.setRecordingId(rid);
        upd.setChunk(1);
        upd.setRecordingData(Map.of("ver", 1, "chet", 20));
        Map<String, Object> uResp = svc.recordingV2Update(upd, "http://localhost:8443");
        assertEquals("OK", uResp.get("status"));

        RecordingGetRequest getReq = new RecordingGetRequest();
        getReq.setRecordingId(rid);
        Map<String, Object> gResp = svc.recordingV2Get(getReq, "http://localhost:8443");
        assertEquals("OK", gResp.get("status"));
        assertTrue(String.valueOf(gResp.get("link")).contains(rid + ".ndjson"));

        ResponseEntity<byte[]> full = svc.serveRecordingUgc("u1/" + rid + ".ndjson", null);
        assertEquals(HttpStatus.OK, full.getStatusCode());
        assertNotNull(full.getBody());
        assertTrue(full.getBody().length > 10);

        ResponseEntity<byte[]> partial = svc.serveRecordingUgc("u1/" + rid + ".ndjson", "bytes=0-4");
        assertEquals(HttpStatus.PARTIAL_CONTENT, partial.getStatusCode());
        assertEquals(5, partial.getBody().length);

        ResponseEntity<byte[]> invalidRange = svc.serveRecordingUgc("u1/" + rid + ".ndjson", "bytes=999999-1000000");
        assertEquals(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE, invalidRange.getStatusCode());
    }

    @Test
    void stageSetAndGetAndApartments() {
        StageServiceImpl stageSvc = new StageServiceImpl(new StageStore(propsWithTempConfigDir()));

        StageSetRequest setReq = new StageSetRequest();
        setReq.setUser("u1");
        setReq.setLevelId("CandleSpace");
        setReq.setProps(List.of(Map.of("name", "Prop_Chair", "pos", "(1,0,1)")));
        assertEquals("OK", stageSvc.setStage(setReq).get("status"));

        StageGetRequest getReq = new StageGetRequest();
        getReq.setUser("u1");
        getReq.setLevelId("CandleSpace");
        Map<String, Object> got = stageSvc.getStage(getReq);
        assertEquals("OK", got.get("status"));
        assertEquals("CandleSpace_CNDL", got.get("stage_id"));
        assertEquals(1, ((List<?>) got.get("props")).size());

        assertEquals("success", stageSvc.leaveApartment().get("result"));
        assertEquals("success", stageSvc.updateApartmentStatus().get("result"));
    }

    @Test
    void reservationAndRoomSetJoinable() {
        ReservationServiceImpl resSvc = new ReservationServiceImpl();
        Map<String, Object> res = resSvc.reserve();
        assertEquals(true, res.get("status"));
        assertEquals("OK", res.get("msg"));

        AccountRoomServiceImpl roomSvc = new AccountRoomServiceImpl(
                userService, gameServerService, serverAssignmentService,
                userOnlineStatusService, new ConfigFileReader(propsWithTempConfigDir())
        );
        SetJoinableRequest req = new SetJoinableRequest();
        req.setJoinable(true);
        assertEquals(true, roomSvc.setJoinable(req).get("joinable"));
    }
}
