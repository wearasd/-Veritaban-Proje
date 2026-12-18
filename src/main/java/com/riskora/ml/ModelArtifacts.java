package com.riskora.ml;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/**
 * Eğitilmiş modelin ({@code .pb}), ön işleme parametrelerinin ve değerlendirme metriklerinin
 * diskte saklandığı dosya yollarını yöneten bileşen.
 */
@Component
public class ModelArtifacts {
    private final Path directory;

    public ModelArtifacts(@Value("${riskora.model-dir:model-artifacts}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public Path directory() {
        return directory;
    }

    public Path modelPath() {
        return directory.resolve("credit-default-model.pb");
    }

    public Path preprocessingPath() {
        return directory.resolve("preprocessing.json");
    }

    public Path metricsPath() {
        return directory.resolve("model_metrics.json");
    }

    public boolean complete() {
        return modelPath().toFile().isFile()
                && preprocessingPath().toFile().isFile()
                && metricsPath().toFile().isFile();
    }
}
