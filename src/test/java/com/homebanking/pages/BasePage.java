package com.homebanking.pages;

import com.homebanking.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** Elementos compartidos por todas las vistas: menú lateral, modal de confirmación y toasts. */
public abstract class BasePage {

    protected final Page page;

    protected BasePage(TestContext ctx) {
        this.page = ctx.page();
    }

    /** Navega desde el menú lateral y devuelve la sección mostrada. */
    public Locator goTo(String menuOption) {
        Locator item = page.locator(".menu-item").filter(new Locator.FilterOptions().setHasText(menuOption));
        String view = item.getAttribute("data-view");
        item.click();
        return page.locator("#" + view + "-section");
    }

    public Locator modal() {
        return page.locator("#modal.show");
    }

    public Locator modalTitle() {
        return page.locator("#modal-title");
    }

    public Locator modalBody() {
        return page.locator("#modal-body");
    }

    public void confirmModal() {
        button(modal(), "Confirmar").click();
    }

    public void cancelModal() {
        button(modal(), "Cancelar").click();
    }

    public Locator toast() {
        return page.locator("#toast-container .toast-message").last();
    }

    /** Botón por su texto visible, buscado solo dentro de {@code scope}. */
    protected Locator button(Locator scope, String name) {
        return scope.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(name));
    }

    /** Selecciona la opción cuyo texto contiene {@code text} (las etiquetas incluyen saldos dinámicos). */
    protected void selectByText(Locator select, String text) {
        String value = select.locator("option")
                .filter(new Locator.FilterOptions().setHasText(text)).first()
                .getAttribute("value");
        select.selectOption(value);
    }
}
