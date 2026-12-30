package dev.prefex.lightestlamp.machine.gascentrifuge;

import com.mojang.blaze3d.platform.InputConstants;
import dev.prefex.lightestlamp.Config;
import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.util.network.PacketButtonModeControl;
import dev.prefex.lightestlamp.util.network.PacketButtonRedstone;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("NullableProblems")
public class GasCentrifugeScreen extends AbstractContainerScreen<GasCentrifugeMenu>
{
    public static final Identifier texture = Identifier.fromNamespaceAndPath(Util.MOD_ID, "textures/gui/container/gas_centrifuge.png");
    private final GasCentrifugeMenu sc;

    public GasCentrifugeScreen(GasCentrifugeMenu screenContainer, Inventory inv, Component titleIn)
    {
        super(screenContainer, inv, titleIn);
        sc = screenContainer;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float pPartialTick) {
        super.extractRenderState(graphics, x, y, pPartialTick);

        String redstone_tooltip = switch (sc.data.get(1)) {
            case 0 -> "tooltip.lightestlamp.machine.redstone_ignore";
            case 1 -> "tooltip.lightestlamp.machine.redstone_off";
            case 2 -> "tooltip.lightestlamp.machine.redstone_on";
            default -> "tooltip.lightestlamp.machine.redstone_na";
        };
        String power_tooltip = switch (sc.data.get(4)) {
            case 0 -> "tooltip.lightestlamp.machine.passive_mode";
            case 1 -> "tooltip.lightestlamp.machine.normal_mode";
            case 2 -> "tooltip.lightestlamp.machine.overclock_mode";
            default -> "tooltip.lightestlamp.machine.mode_na";
        };
        String status_tooltip = switch (sc.data.get(6)) {
            case 0 -> "tooltip.lightestlamp.machine.valid";
            case 1 -> "tooltip.lightestlamp.machine.info_passive_mode";
            case 2 -> "tooltip.lightestlamp.machine.info_no_energy";
            case 3 -> "tooltip.lightestlamp.machine.info_redstone_disabled";
            case 4 -> "tooltip.lightestlamp.machine.info_no_input";
            case 5 -> "tooltip.lightestlamp.machine.info_invalid_input";
            case 6 -> "tooltip.lightestlamp.machine.err_output_full";
            case 7 -> "tooltip.lightestlamp.machine.err_extra_centrifugable_required";
            default -> "tooltip.lightestlamp.machine.err_na";
        };

        int marginHorizontal = (width - imageWidth) / 2;
        int marginVertical = (height - imageHeight) / 2;

        HoverChecker checker = new HoverChecker(marginHorizontal+9,marginHorizontal+20,marginVertical+20,marginVertical+9);
        if (checker.checkHover(x,y))
        {
            graphics.setComponentTooltipForNextFrame(font, Collections.singletonList(Component.translatable(redstone_tooltip)),x+4,y+4);
        }
        if(Config.ENERGY_MODE.get() != Config.EnergyModes.passive_only) {
            checker = new HoverChecker(marginHorizontal + 25, marginHorizontal + 36, marginVertical + 20, marginVertical + 9);
            if (checker.checkHover(x, y)) {
                graphics.setComponentTooltipForNextFrame(font, formatUTooltip(power_tooltip), x + 4, y + 4);
            }
        }
        // Valid/Info/Error
        checker = new HoverChecker(marginHorizontal+41,marginHorizontal+54,marginVertical+20,marginVertical+9);
        if (checker.checkHover(x,y))
        {
            graphics.setComponentTooltipForNextFrame(font, formatUTooltip(status_tooltip),x+4,y+4);
        }
        // Energy bar
        checker = new HoverChecker(marginHorizontal+153,marginHorizontal+166,marginVertical+70,marginVertical+19);
        if (checker.checkHover(x,y))
        {
            float power_percent = convertToWatts()/convertMaxToWatts();
            graphics.setComponentTooltipForNextFrame(font, List.of(
                    Component.translatable("tooltip.lightestlamp.machine.energy_stored"),
                    Component.literal(getMenu().data.get(5)+"/"+(1600*GasCentrifugeBlockEntity.magic)+" FE"),
                    Component.literal(convertToWatts()+"/"+convertMaxToWatts()+" W"),
                    Component.literal(Math.round(power_percent*10000)/100+"%")
                            .withStyle(Style.EMPTY.withColor(power_percent < 0.5f ?
                                    blend(new Color(0xff0000),new Color(0xffff00),power_percent*2f).getRGB()
                                    : blend(new Color(0xffff00),new Color(0x00ff00),power_percent*2f-1f).getRGB()
                            ))
            ),x+4,y+4);
        }
    }

    private Color blend( Color c1, Color c2, float ratio) {
        if ( ratio > 1f ) ratio = 1f;
        else if ( ratio < 0f ) ratio = 0f;
        float iRatio = 1.0f - ratio;

        int i1 = c1.getRGB();
        int i2 = c2.getRGB();

        int a1 = (i1 >> 24 & 0xff);
        int r1 = ((i1 & 0xff0000) >> 16);
        int g1 = ((i1 & 0xff00) >> 8);
        int b1 = (i1 & 0xff);

        int a2 = (i2 >> 24 & 0xff);
        int r2 = ((i2 & 0xff0000) >> 16);
        int g2 = ((i2 & 0xff00) >> 8);
        int b2 = (i2 & 0xff);

        int a = (int)((a1 * iRatio) + (a2 * ratio));
        int r = (int)((r1 * iRatio) + (r2 * ratio));
        int g = (int)((g1 * iRatio) + (g2 * ratio));
        int b = (int)((b1 * iRatio) + (b2 * ratio));

        return new Color( a << 24 | r << 16 | g << 8 | b );
    }

    private float convertToWatts() {
        return Math.round((getMenu().data.get(5) / 400f)*100f)/100f;
    }
    private float convertMaxToWatts() {
        return Math.round(((1600*GasCentrifugeBlockEntity.magic) / 400f)*100f)/100f;
    }

    private List<Component> formatUTooltip(String utooltip) {
        return Arrays.stream(I18n.get(utooltip).replace("Format error: ", "*").split("¬"))
                .map(line -> {
                    ChatFormatting color = line.contains("§7") ? ChatFormatting.GRAY
                            : line.contains("§c") ? ChatFormatting.RED
                            : line.contains("§a") ? ChatFormatting.GREEN
                            : ChatFormatting.WHITE;
                    String text = line.replace("§r", "").replace("§7", "")
                            .replace("§c", "").replace("§a", "");
                    return (Component) Component.literal(text).withStyle(color);
                })
                .toList();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.extractBackground(graphics, pMouseX, pMouseY, pPartialTick);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, this.imageWidth, this.imageHeight, 256,256);

        int i = this.leftPos;
        int j = this.topPos;

        if (this.menu.func_217061_l()) {
            int k = this.menu.getBurnLeftScaled()*2; // GasCentrifugeMenu
            if (k >= 300)
                k = 299;
            textureBlit(graphics, i + 41 + 17 - k, j + 54, 194 - k, 100, k + 1,  5);
        }
        if (sc.data.get(4)!=0){
            int m = (int) this.sc.getLiquidScaled(); // GasCentrifugeMenu
            textureBlit(graphics, i + 153, j + 19 + 50 - m + 1 - 3, 204, 99 - m - 1, 13, m + 1);
            if (sc.data.get(4)==2)
                textureBlit(graphics, i + 153, j + 63, 176, 94, 13, 5);
        } else {
            textureBlit(graphics, i + 153, j + 19 + 1 - 3, 218, 99 - 1 - 50, 14, 51);
        }

        int marginHorizontal = (width - imageWidth) / 2;
        int marginVertical = (height - imageHeight) / 2;
        // Left button: clickable redstone mode.
        switch (sc.data.get(1)) {
            case 0 -> textureBlit(graphics, marginHorizontal + 9, marginVertical + 9, 176, 128, 12, 12);
            case 1 -> textureBlit(graphics, marginHorizontal + 9, marginVertical + 9, 176, 141, 12, 12);
            case 2 -> textureBlit(graphics, marginHorizontal + 9, marginVertical + 9, 176, 154, 12, 12);
        }
        if(Config.ENERGY_MODE.get() != Config.EnergyModes.passive_only) {
            switch (sc.data.get(4)) {
                case 0 -> textureBlit(graphics, marginHorizontal + 25, marginVertical + 9, 192, 128, 12, 12);
                case 1 -> textureBlit(graphics, marginHorizontal + 25, marginVertical + 9, 192, 141, 12, 12);
                case 2 -> textureBlit(graphics, marginHorizontal + 25, marginVertical + 9, 192, 154, 12, 12);
            }
        }
        // Right indicator: read-only machine status (valid/info/error).
        int statusIcon = sc.data.get(6) == 0 ? 0 : sc.data.get(6) >= 5 ? 2 : 1;
        switch (statusIcon) {
            case 0 -> textureBlit(graphics, marginHorizontal + 41, marginVertical + 9, 176, 167, 12, 12);
            case 1 -> textureBlit(graphics, marginHorizontal + 41, marginVertical + 9, 176, 180, 12, 12);
            case 2 -> textureBlit(graphics, marginHorizontal + 41, marginVertical + 9, 176, 193, 12, 12);
        }

        int l = this.menu.getCookProgressionScaled(); // GasCentrifugeMenu
        textureBlit(graphics, i + 63, j + 34, 176, 14, l + 1, 16);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int marginHorizontal = (width - imageWidth) / 2;
        int marginVertical = (height - imageHeight) / 2;

        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        // Clicked Redstone button
        if (mouseX - marginHorizontal >= 9 && mouseX - marginHorizontal <= 20)
        {
            if (mouseY - marginVertical >= 9 && mouseY - marginVertical <= 20)
            {
                if (sc.data.get(1) == 2)
                {
                    sc.data.set(1, 0);
                } else {
                    sc.data.set(1, sc.data.get(1)+1);
                }
                ClientPacketDistributor.sendToServer(new PacketButtonRedstone(sc.getBlockPos()));
                return true;
            }
        }
        // Clicked Power button
        if(Config.ENERGY_MODE.get() != Config.EnergyModes.passive_only) {
            if (mouseX - marginHorizontal >= 25 && mouseX - marginHorizontal <= 36) {
                if (mouseY - marginVertical >= 9 && mouseY - marginVertical <= 20) {
                    sc.data.set(4, Config.ENERGY_MODE.get().next(sc.data.get(4)));
                    ClientPacketDistributor.sendToServer(new PacketButtonModeControl(sc.getBlockPos(), sc.data.get(4)));
                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubleClick); //Forge, Call parent to release buttons
    }
    
    private void textureBlit(GuiGraphicsExtractor graphics, int x, int y, int offsetX, int offsetY, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, offsetX, offsetY, width, height, 256, 256);
    }

    public class HoverChecker{
        double buttonX0,buttonX1,buttonY0,buttonY1;

        public HoverChecker(double buttonX0, double buttonX1,double buttonY0, double buttonY1){
            this.buttonX0 = buttonX0;
            this.buttonX1 = buttonX1;
            this.buttonY0 = buttonY0;
            this.buttonY1 = buttonY1;
        }

        public boolean checkHover(double mouseX, double mouseY){
            return mouseX >= buttonX0 && mouseY >= buttonY1 && mouseX <= buttonX1 && mouseY <= buttonY0;
        }
    }
}
