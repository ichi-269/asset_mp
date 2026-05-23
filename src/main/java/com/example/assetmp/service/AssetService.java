package com.example.assetmp.service;

import com.example.assetmp.dto.CategorySummary;
import com.example.assetmp.dto.MonthlyTotal;
import com.example.assetmp.dto.PeriodSummary;
import com.example.assetmp.entity.Asset;
import com.example.assetmp.exception.ResourceNotFoundException;
import com.example.assetmp.mapper.AssetMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class AssetService {

    private static final Set<String> VALID_PERIODS = Set.of("all", "last_year");

    private final AssetMapper assetMapper;

    public AssetService(AssetMapper assetMapper) {
        this.assetMapper = assetMapper;
    }

    public List<Asset> findByUserId(Long userId) {
        return assetMapper.selectByUserId(userId);
    }

    /**
     * 資産を取得する。指定された ID がログインユーザーの所有でない場合は 404 を返す。
     *
     * @param id     資産 ID
     * @param userId ログインユーザー ID
     * @return 資産エンティティ
     * @throws ResourceNotFoundException 資産が存在しない、または他ユーザーの所有の場合
     */
    public Asset findByIdAndUserId(Long id, Long userId) {
        Asset asset = assetMapper.selectByIdAndUserId(id, userId);
        if (asset == null) {
            // 存在しない場合も他ユーザーの場合も 404（リソース存在を攻撃者に知らせない）
            throw new ResourceNotFoundException("Asset not found: " + id);
        }
        return asset;
    }

    @Transactional
    public void create(Asset asset) {
        assetMapper.insert(asset);
    }

    @Transactional
    public void update(Asset asset) {
        findByIdAndUserId(asset.getId(), asset.getUserId());
        assetMapper.update(asset);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        findByIdAndUserId(id, userId);
        assetMapper.deleteByIdAndUserId(id, userId);
    }

    public BigDecimal sumLatestMonthByUserId(Long userId) {
        BigDecimal result = assetMapper.sumAmountLatestMonth(userId);
        return result != null ? result : BigDecimal.ZERO;
    }

    public LocalDate findLatestRecordedDate(Long userId) {
        return assetMapper.selectLatestRecordedDate(userId);
    }

    public List<CategorySummary> sumCategoryLatestMonthByUserId(Long userId) {
        return assetMapper.selectCategoryLatestMonth(userId);
    }

    public BigDecimal sumByUserIdAndPeriod(Long userId, String period) {
        if (!VALID_PERIODS.contains(period)) {
            throw new IllegalArgumentException("Invalid period: " + period);
        }
        BigDecimal result = assetMapper.sumAmountByUserIdAndPeriod(userId, period);
        return result != null ? result : BigDecimal.ZERO;
    }

    public List<CategorySummary> sumByCategoryAndPeriod(Long userId, String period) {
        if (!VALID_PERIODS.contains(period)) {
            throw new IllegalArgumentException("Invalid period: " + period);
        }
        return assetMapper.selectCategorySummaryByPeriod(userId, period);
    }

    public List<PeriodSummary> sumMonthlyPeriodByPeriod(Long userId, String period) {
        if (!VALID_PERIODS.contains(period)) {
            throw new IllegalArgumentException("Invalid period: " + period);
        }
        return assetMapper.selectMonthlyPeriodSummaryByPeriod(userId, period);
    }

    public List<MonthlyTotal> sumByMonthAndPeriod(Long userId, String period) {
        if (!VALID_PERIODS.contains(period)) {
            throw new IllegalArgumentException("Invalid period: " + period);
        }
        return assetMapper.selectMonthlyTotalsByPeriod(userId, period);
    }
}
