package com.example.assetmp.mapper;

import com.example.assetmp.dto.CategorySummary;
import com.example.assetmp.dto.MonthlyTotal;
import com.example.assetmp.dto.PeriodSummary;
import com.example.assetmp.entity.Asset;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AssetMapper {

    List<Asset> selectByUserId(@Param("userId") Long userId);

    Asset selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    void insert(Asset asset);

    void update(Asset asset);

    void deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    BigDecimal sumAmountByUserIdAndPeriod(@Param("userId") Long userId, @Param("period") String period);

    BigDecimal sumAmountLatestMonth(@Param("userId") Long userId);

    LocalDate selectLatestRecordedDate(@Param("userId") Long userId);

    List<CategorySummary> selectCategorySummaryByPeriod(@Param("userId") Long userId, @Param("period") String period);

    List<CategorySummary> selectCategoryLatestMonth(@Param("userId") Long userId);

    List<PeriodSummary> selectMonthlyPeriodSummaryByPeriod(@Param("userId") Long userId, @Param("period") String period);

    List<MonthlyTotal> selectMonthlyTotalsByPeriod(@Param("userId") Long userId, @Param("period") String period);
}
