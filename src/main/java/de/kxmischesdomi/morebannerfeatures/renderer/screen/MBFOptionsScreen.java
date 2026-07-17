package de.kxmischesdomi.morebannerfeatures.renderer.screen;

import de.kxmischesdomi.morebannerfeatures.core.config.MBFConfigManager;
import de.kxmischesdomi.morebannerfeatures.core.config.options.IOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * @author KxmischesDomi | https://github.com/kxmischesdomi
 * @since 1.0
 */
public class MBFOptionsScreen extends OptionsSubScreen {

	private final Screen previous;
	private OptionsList buttonList;

	@SuppressWarnings("resource")
	public MBFOptionsScreen(Screen previous) {
		super(previous, Minecraft.getInstance().options, Component.translatable("mbf.options"));
		this.previous = previous;
	}

	protected void init() {
		// OptionsList's constructor changed from a 6-arg position-based one (client, width, top,
		// bottom, itemHeight) to a 3-arg one (client, width, OptionsSubScreen) that derives its size
		// from the screen's own HeaderAndFooterLayout -- since this screen doesn't use that layout
		// system (unlike the base class's own intended addTitle/addContents/addFooter flow), the size
		// is fixed up manually right after construction via updateSizeAndPosition, reproducing the
		// original top=32/bottom=height-32 bounds exactly.
		this.buttonList = new OptionsList(this.minecraft, this.width, this);
		this.buttonList.updateSizeAndPosition(this.width, this.height - 64, 32);
		this.buttonList.addSmall(getAllToDisplay());
		this.addWidget(this.buttonList);
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
			MBFConfigManager.save();
			this.minecraft.setScreen(this.previous);
		}).bounds(this.width / 2 - 100, this.height - 27, 200, 20).createNarration(supplier -> MutableComponent.create(CommonComponents.GUI_DONE.getContents())).build());
	}

	// OptionsSubScreen's addOptions() became abstract in 1.21.1 (part of its own addTitle/addContents/
	// addFooter template-method flow) -- this screen bypasses that flow entirely via its own init()
	// override above, so this only needs to satisfy the abstract contract, not do anything.
	@Override
	protected void addOptions() {
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
		// renderBackground(GuiGraphics) no longer exists -- only the 4-arg overload remains.
		this.renderBackground(guiGraphics, mouseX, mouseY, delta);
		this.buttonList.render(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 5, 0xffffff);
		super.render(guiGraphics, mouseX, mouseY, delta);
		// basicListRender doesn't exist anywhere in the real 1.21.1 vanilla/Fabric/ModMenu API surface
		// (checked all three) -- removed rather than guessed at; the list is already rendered above
		// and super.render() already covers the rest of the base screen's own rendering.
	}

	public void removed() {
		MBFConfigManager.save();
	}

	public static OptionInstance<?>[] getAllToDisplay() {
		return MBFConfigManager.getAllOptions().stream().filter(IOption::shouldDisplay).map(iOption -> ((OptionInstance<?>) iOption.toOption())).toArray(OptionInstance[]::new);
	}

}
