package com.example.CookingDaddy.Util;

import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Redirect
 */
public class Redirect {
	public static <T> String formWithBindingResult(
			String formName,
			String url,
			T form,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute(formName, form);
		redirectAttributes.addFlashAttribute(BindingResult.MODEL_KEY_PREFIX + formName, bindingResult);
		return url;
	}
}
