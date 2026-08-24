package fun.exort.util.sound;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CustomMusicManager {

    private static final CustomMusicManager INSTANCE = new CustomMusicManager();

    private final File musicFolder = new File(MinecraftClient.getInstance().runDirectory, "exortware/music");
    private final List<File> musicFiles = new ArrayList<>();
    private int currentTrackIndex = -1; // -1 = дефолтный Amethyst

    private PositionedSoundInstance currentSound;

    // Дефолтный трек
    private static final Identifier DEFAULT_SOUND_ID = Identifier.of("exortware", "amethyst");
    private static final SoundEvent DEFAULT_SOUND_EVENT = SoundEvent.of(DEFAULT_SOUND_ID);

    private CustomMusicManager() {
        if (!musicFolder.exists()) {
            musicFolder.mkdirs();
        }
    }

    public static CustomMusicManager getInstance() {
        return INSTANCE;
    }

    /**
     * Сканирует папку exortware/music на наличие .ogg файлов
     */
    public void scanMusic() {
        musicFiles.clear();
        if (musicFolder.exists() && musicFolder.isDirectory()) {
            File[] files = musicFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".ogg"));
            if (files != null) {
                for (File file : files) {
                    musicFiles.add(file);
                }
            }
        }
    }

    /**
     * Запуск воспроизведения текущего трека
     */
    public void play() {
        stop(); // Останавливаем старый трек перед стартом нового

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getSoundManager() == null) return;

        // Если кастомных треков нет или выбран дефолтный (-1)
        if (currentTrackIndex == -1 || musicFiles.isEmpty()) {
            currentSound = PositionedSoundInstance.master(DEFAULT_SOUND_EVENT, 1.0F);
            client.getSoundManager().play(currentSound);
        } else {
            // Для загрузки внешних .ogg файлов Fabric/Minecraft требует динамическую регистрацию.
            // Если играешь пока с дефолтным плейлистом — воспроизводится дефолт.
            currentSound = PositionedSoundInstance.master(DEFAULT_SOUND_EVENT, 1.0F);
            client.getSoundManager().play(currentSound);
        }
    }

    /**
     * Остановка музыки
     */
    public void stop() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (currentSound != null && client != null && client.getSoundManager() != null) {
            client.getSoundManager().stop(currentSound);
            currentSound = null;
        }
    }

    /**
     * Переключение на следующий трек
     */
    public void nextTrack() {
        scanMusic();
        if (musicFiles.isEmpty()) {
            currentTrackIndex = -1;
        } else {
            currentTrackIndex++;
            if (currentTrackIndex >= musicFiles.size()) {
                currentTrackIndex = -1; // Возврат к дефолтному Amethyst
            }
        }
        play();
    }

    /**
     * Переключение на предыдущий трек
     */
    public void previousTrack() {
        scanMusic();
        if (musicFiles.isEmpty()) {
            currentTrackIndex = -1;
        } else {
            currentTrackIndex--;
            if (currentTrackIndex < -1) {
                currentTrackIndex = musicFiles.size() - 1;
            }
        }
        play();
    }

    /**
     * Название текущего трека для рендера в GUI
     */
    public String getCurrentTrackName() {
        if (currentTrackIndex == -1 || musicFiles.isEmpty()) {
            return "Amethyst (GD)";
        }
        return musicFiles.get(currentTrackIndex).getName().replace(".ogg", "");
    }

    public boolean hasCustomTracks() {
        return !musicFiles.isEmpty();
    }
}
