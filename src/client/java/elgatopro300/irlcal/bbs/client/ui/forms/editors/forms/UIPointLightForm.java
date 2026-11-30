package elgatopro300.irlcal.bbs.client.ui.forms.editors.forms;

import elgatopro300.irlcal.bbs.client.ui.forms.editors.panels.UILightEffectsPanel;
import elgatopro300.irlcal.bbs.client.ui.forms.editors.panels.UIPointLightFormPanel;
import elgatopro300.irlcal.bbs.forms.PointLightForm;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.utils.icons.Icons;

public class UIPointLightForm extends UIForm<PointLightForm>
{
    public UIPointLightForm()
    {
        super();

        this.defaultPanel = new UIPointLightFormPanel(this);

        this.registerPanel(this.defaultPanel, IKey.constant("Point light"), Icons.LIGHT);
        this.registerPanel(new UILightEffectsPanel<>(this, true), IKey.constant("Volumetric (this light)"), Icons.SUN);
        this.registerPanel(new UILightEffectsPanel<>(this, false), IKey.constant("Outline (this light)"), Icons.OUTLINE);
        this.registerDefaultPanels();
    }
}
