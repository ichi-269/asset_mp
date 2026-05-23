package com.example.assetmp.controller;

import com.example.assetmp.dto.AssetForm;
import com.example.assetmp.dto.LoginUser;
import com.example.assetmp.entity.Asset;
import com.example.assetmp.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/assets")
public class AssetController {

    static final List<String> CATEGORIES = List.of("株式", "債券", "現金", "不動産", "その他");

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public String list(Model model, @AuthenticationPrincipal LoginUser loginUser) {
        model.addAttribute("assets", assetService.findByUserId(loginUser.getUserId()));
        return "assets/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("assetForm", new AssetForm());
        model.addAttribute("categories", CATEGORIES);
        return "assets/new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute AssetForm form,
                         BindingResult result,
                         Model model,
                         @AuthenticationPrincipal LoginUser loginUser) {
        if (result.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            return "assets/new";
        }
        Asset asset = toAsset(form, loginUser.getUserId());
        assetService.create(asset);
        return "redirect:/assets";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           Model model,
                           @AuthenticationPrincipal LoginUser loginUser) {
        Asset asset = assetService.findByIdAndUserId(id, loginUser.getUserId());
        model.addAttribute("assetForm", toForm(asset));
        model.addAttribute("assetId", id);
        model.addAttribute("categories", CATEGORIES);
        return "assets/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute AssetForm form,
                         BindingResult result,
                         Model model,
                         @AuthenticationPrincipal LoginUser loginUser) {
        if (result.hasErrors()) {
            model.addAttribute("assetId", id);
            model.addAttribute("categories", CATEGORIES);
            return "assets/edit";
        }
        Asset asset = toAsset(form, loginUser.getUserId());
        asset.setId(id);
        try {
            assetService.update(asset);
        } catch (DataIntegrityViolationException e) {
            // uk_assets_user_date_category (user_id, recorded_date, category) の UNIQUE 制約違反を想定
            model.addAttribute("assetId", id);
            model.addAttribute("categories", CATEGORIES);
            model.addAttribute("duplicateError", "同じ年月・カテゴリのデータがすでに存在します。");
            return "assets/edit";
        }
        return "redirect:/assets";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal LoginUser loginUser) {
        assetService.delete(id, loginUser.getUserId());
        return "redirect:/assets";
    }

    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    private Asset toAsset(AssetForm form, Long userId) {
        Asset asset = new Asset();
        asset.setUserId(userId);
        asset.setAmount(form.getAmount());
        asset.setCategory(form.getCategory());
        asset.setRecordedDate(YearMonth.parse(form.getRecordedMonth(), MONTH_FORMATTER).atDay(1));
        return asset;
    }

    private AssetForm toForm(Asset asset) {
        AssetForm form = new AssetForm();
        form.setAmount(asset.getAmount());
        form.setCategory(asset.getCategory());
        form.setRecordedMonth(asset.getRecordedDate().format(MONTH_FORMATTER));
        return form;
    }
}
