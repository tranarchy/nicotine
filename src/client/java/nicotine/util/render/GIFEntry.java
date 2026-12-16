package nicotine.util.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static nicotine.util.Common.mc;
import static nicotine.util.Common.modMetadata;

public class GIFEntry {
    public static final List<GIFEntry> gifImages = new ArrayList<>();

    @Nullable
    public static GIFEntry getGIFEntry() {
        if (gifImages.isEmpty())
            return null;

        GIFEntry gifEntry = gifImages.getFirst();

        gifImages.add(gifEntry);
        gifImages.removeFirst();

        return gifEntry;
    }

    public static void extractGIFImages(File file) {
        gifImages.forEach(gifEntry -> gifEntry.nativeImage.close());
        gifImages.clear();

        try {
            String formatName;

            int indexForExtension = file.getName().lastIndexOf('.');

            if (indexForExtension == -1)
                formatName = "gif";
            else
                formatName = file.getName().substring(indexForExtension + 1);

            ImageReader reader = ImageIO.getImageReadersByFormatName(formatName).next();
            ImageInputStream stream = ImageIO.createImageInputStream(file);
            reader.setInput(stream);

            int count = reader.getNumImages(true);
            for (int i = 0; i < count; i++) {
                BufferedImage frame = reader.read(i);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                ImageIO.write(frame, "png", byteArrayOutputStream);

                byte[] bytes = byteArrayOutputStream.toByteArray();

                String identifierPath = String.format("gifimage%d", i);
                Identifier identifier = Identifier.fromNamespaceAndPath(modMetadata.getName(), identifierPath);

                NativeImage nativeImage = NativeImage.read(bytes);

                TextureContents textureContents = new TextureContents(nativeImage, new TextureMetadataSection(false, false, MipmapStrategy.MEAN, 0.0F));
                TextureProvider2d textureProvider2d = new TextureProvider2d() {
                  @Override
                  public TextureContents prepareState(final ResourceManager resourceManager, final Identifier identifier) throws IOException {
                      return textureContents;
                  }
                };

                mc.getTextureManager().registerProvider(identifier, textureProvider2d);

                gifImages.add(new GIFEntry(identifier, nativeImage, bytes));
            }

            stream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Identifier identifier;
    public NativeImage nativeImage;
    public byte[] bytes;

    public GIFEntry(Identifier identifier, NativeImage nativeImage, byte[] bytes) {
        this.identifier = identifier;
        this.nativeImage = nativeImage;
        this.bytes = bytes;
    }
}
