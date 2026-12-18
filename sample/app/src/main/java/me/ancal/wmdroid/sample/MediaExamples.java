package me.ancal.wmdroid.sample;

import static me.ancal.wmdroid.sample.Example.types;

import android.net.Uri;
import android.view.View;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import me.ancal.wmdroid.sample.Example.Group;
import me.ancal.wmdroid.sdk.*;

/** Media player panels and sound options. The tone is generated, so no audio file ships. */
final class MediaExamples {
    private MediaExamples() {}

    static void register(List<Example> out) {
        out.add(new Example("media", Group.MEDIA, "미디어 플레이어", "Media player",
                types("WmMediaView", "WmMediaQueue"), MediaExamples::player));
        out.add(new Example("playlist", Group.MEDIA, "재생 목록", "Playlist",
                types("WmMediaPlaylistView"), MediaExamples::playlist));
        out.add(new Example("library", Group.MEDIA, "미디어 라이브러리", "Media library",
                types("WmMediaLibraryView"), lab -> new WmMediaLibraryView(lab.activity(), lab.regular(), id -> lab.notice("Command " + id))));
        out.add(new Example("media_properties", Group.MEDIA, "미디어 속성", "Media properties",
                types("WmMediaPropertiesView"), MediaExamples::properties));
        out.add(new Example("touch", Group.MEDIA, "터치음 옵션", "Touch sound options",
                types("WmTouchSoundOptions", "WmVolumeFeedback"), lab -> new WmTouchSoundOptions(lab.activity(), lab.regular(), lab.language(),
                        false, 1, (enabled, level) -> lab.notice("enabled=" + enabled + "; level=" + level))));
    }

    /** Close the player when leaving, or its MediaPlayer keeps running. */
    static View player(Lab lab) {
        WmMediaView media = new WmMediaView(lab.activity(), lab.regular(), lab.bold());
        media.setPlaylist(new WmMediaQueue.Entry[] {new WmMediaQueue.Entry(tone(lab), "SDK tone")}, 0, false);
        lab.onLeave(media::close);
        return media;
    }

    static View playlist(Lab lab) {
        WmMediaPlaylistView playlist = new WmMediaPlaylistView(lab.activity(), lab.regular(), id -> lab.notice("Command " + id));
        playlist.setEntries(new WmMediaQueue.Entry[] {new WmMediaQueue.Entry(tone(lab), "Example track")}, 0);
        return playlist;
    }

    static View properties(Lab lab) {
        WmMediaPropertiesView properties = new WmMediaPropertiesView(lab.activity(), lab.regular(), lab.bold());
        properties.setValues(new String[] {"Example artist", "Example album", "Example artist", "Example track", "Instrumental",
                "0:05", "PCM", "Mono 16-bit", null, null, "app sample", "1", "128 kbps"});
        return properties;
    }

    /** Writes the tone to the cache and returns the content URI SampleAudioProvider serves. */
    private static Uri tone(Lab lab) {
        File file = new File(lab.activity().getCacheDir(), "sdk-tone.wav");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(wave());
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot write the example tone", failure);
        }
        return Uri.parse("content://" + lab.activity().getPackageName() + ".media/sdk-tone");
    }

    /** Five seconds of 440 Hz: 16 kHz mono 16-bit PCM with 50 ms fades. */
    static byte[] wave() {
        int frames = 80000, data = frames * 2;
        ByteBuffer b = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + data).put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII));
        b.putInt(16).putShort((short) 1).putShort((short) 1).putInt(16000).putInt(32000).putShort((short) 2).putShort((short) 16);
        b.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(data);
        for (int i = 0; i < frames; i++) {
            double fade = Math.min(1, Math.min(i / 800.0, (frames - i) / 800.0));
            b.putShort((short) (int) (2400 * fade * Math.sin(2 * Math.PI * 440 * i / 16000)));
        }
        return b.array();
    }
}
