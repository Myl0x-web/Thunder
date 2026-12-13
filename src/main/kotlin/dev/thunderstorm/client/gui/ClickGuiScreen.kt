package dev.thunderstorm.client.gui

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.ModuleManager
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.ModeSetting
import dev.thunderstorm.client.modules.settings.NumberSetting
import net.minecraft.client.gui.Click
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.input.KeyInput
import net.minecraft.text.Text
import org.lwjgl.glfw.GLFW

class ClickGuiScreen : Screen(Text.literal("ThunderStorm")) {
    private var selectedCategory = Category.COMBAT
    private var scrollOffset = 0
    private var bindingModule: dev.thunderstorm.client.modules.Module? = null
    private val leftPanelWidth = 110

    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        context.fill(0, 0, width, height, 0xEE05050A.toInt())
        context.fill(20, 30, 20 + leftPanelWidth, height - 30, 0xAA0A0A12.toInt())
        var catY = 50
        Category.entries.forEach { cat ->
            val sel = cat == selectedCategory
            context.fill(30, catY, 20 + leftPanelWidth - 10, catY + 28, if (sel) 0xCC1A1A2E.toInt() else 0x88101018.toInt())
            context.drawText(textRenderer, cat.displayName, 42, catY + 9, if (sel) 0xFF00E5FF.toInt() else 0xFFAAAAAA.toInt(), false)
            catY += 36
        }
        val mainX = 20 + leftPanelWidth + 15
        context.fill(mainX, 30, width - 30, height - 30, 0xAA0A0A12.toInt())
        context.drawText(textRenderer, "ThunderStorm | ${selectedCategory.displayName}", mainX + 15, 42, 0xFFFFFFFF.toInt(), false)
        var modY = 70 - scrollOffset
        ModuleManager.getByCategory(selectedCategory).forEach { module ->
            if (modY in 50 until height - 50) {
                context.fill(mainX + 15, modY, width - 45, modY + 22, if (module.enabled) 0xCC0D2B3A.toInt() else 0x99101018.toInt())
                context.drawText(textRenderer, module.name, mainX + 25, modY + 7, if (module.enabled) 0xFF00E5FF.toInt() else 0xFFCCCCCC.toInt(), false)
                if (module.enabled) {
                    var setY = modY + 24
                    module.settings.forEach { s ->
                        val line = when (s) {
                            is BooleanSetting -> "${if (s.value) "[X]" else "[ ]"} ${s.name}"
                            is NumberSetting -> "${s.name}: ${"%.1f".format(s.value)}"
                            is ModeSetting -> "${s.name}: ${s.value}"
                            else -> s.name
                        }
                        context.drawText(textRenderer, line, mainX + 30, setY, 0xFFFFFFFF.toInt(), false)
                        setY += 18
                    }
                }
            }
            modY += 26 + if (module.enabled) module.settings.size * 18 else 0
        }
        bindingModule?.let {
            context.drawCenteredTextWithShadow(textRenderer, "Bind ${it.name}: press key (ESC cancel)", width / 2, height - 25, 0xFFFFFF00.toInt())
        }
        super.render(context, mouseX, mouseY, delta)
    }

    override fun mouseClicked(click: Click, doubled: Boolean): Boolean {
        val mouseX = click.x(); val mouseY = click.y(); val button = click.button()
        var catY = 50.0
        Category.entries.forEach { cat ->
            if (mouseX in 30.0..(20.0 + leftPanelWidth - 10) && mouseY in catY..(catY + 28)) {
                selectedCategory = cat; scrollOffset = 0; return true
            }
            catY += 36
        }
        val mainX = 20 + leftPanelWidth + 15
        var modY = 70 - scrollOffset
        ModuleManager.getByCategory(selectedCategory).forEach { module ->
            val h = 22 + if (module.enabled) module.settings.size * 18 else 0
            if (mouseX in mainX + 15.0..(width - 45.0) && mouseY in modY.toDouble()..(modY + 22.0)) {
                if (button == 0) { module.toggle(); return true }
                if (button == 2) { bindingModule = module; return true }
            }
            if (module.enabled) {
                var setY = modY + 24
                module.settings.forEach { s ->
                    if (mouseY in setY.toDouble()..(setY + 16.0) && mouseX in (mainX + 15.0)..(width - 60.0)) {
                        when (s) {
                            is BooleanSetting -> { s.value = !s.value; return true }
                            is ModeSetting -> { s.cycle(); return true }
                            is NumberSetting -> { s.value = (s.value + s.step).coerceIn(s.min, s.max); return true }
                            else -> {}
                        }
                    }
                    setY += 18
                }
            }
            modY += h + 4
        }
        return super.mouseClicked(click, doubled)
    }

    override fun keyPressed(input: KeyInput): Boolean {
        val keyCode = input.key()
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) bindingModule = null
            else { bindingModule!!.keyBind = keyCode; bindingModule = null }
            return true
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true }
        return super.keyPressed(input)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
        scrollOffset = (scrollOffset - verticalAmount * 12).toInt().coerceAtLeast(0)
        return true
    }

    override fun shouldPause(): Boolean = false
}
