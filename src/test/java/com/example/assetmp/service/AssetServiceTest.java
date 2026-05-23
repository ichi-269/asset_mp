package com.example.assetmp.service;

import com.example.assetmp.entity.Asset;
import com.example.assetmp.exception.ResourceNotFoundException;
import com.example.assetmp.mapper.AssetMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetMapper assetMapper;

    @InjectMocks
    private AssetService assetService;

    @Test
    void findByIdAndUserId_存在する自分の資産_正常に取得できる() {
        Asset expected = asset(1L, 10L);
        when(assetMapper.selectByIdAndUserId(1L, 10L)).thenReturn(expected);

        Asset actual = assetService.findByIdAndUserId(1L, 10L);

        assertThat(actual.getId()).isEqualTo(1L);
        assertThat(actual.getUserId()).isEqualTo(10L);
    }

    @Test
    void findByIdAndUserId_存在しない資産_ResourceNotFoundExceptionをスロー() {
        when(assetMapper.selectByIdAndUserId(99L, 10L)).thenReturn(null);

        assertThrows(
            ResourceNotFoundException.class,
            () -> assetService.findByIdAndUserId(99L, 10L)
        );
    }

    @Test
    void findByIdAndUserId_他ユーザーの資産_ResourceNotFoundExceptionをスロー() {
        // 他ユーザーの資産は mapper が null を返す（WHERE user_id 条件で除外される）
        when(assetMapper.selectByIdAndUserId(1L, 99L)).thenReturn(null);

        assertThrows(
            ResourceNotFoundException.class,
            () -> assetService.findByIdAndUserId(1L, 99L)
        );
    }

    @Test
    void delete_自分の資産_正常に削除できる() {
        Asset existing = asset(1L, 10L);
        when(assetMapper.selectByIdAndUserId(1L, 10L)).thenReturn(existing);

        assetService.delete(1L, 10L);

        verify(assetMapper).deleteByIdAndUserId(1L, 10L);
    }

    @Test
    void delete_他ユーザーの資産_ResourceNotFoundExceptionをスロー() {
        when(assetMapper.selectByIdAndUserId(1L, 99L)).thenReturn(null);

        assertThrows(
            ResourceNotFoundException.class,
            () -> assetService.delete(1L, 99L)
        );
        verify(assetMapper, never()).deleteByIdAndUserId(anyLong(), anyLong());
    }

    @Test
    void sumMonthlyPeriodByPeriod_全期間_Mapperが呼ばれる() {
        when(assetMapper.selectMonthlyPeriodSummaryByPeriod(10L, "all")).thenReturn(java.util.List.of());

        var result = assetService.sumMonthlyPeriodByPeriod(10L, "all");

        assertThat(result).isNotNull();
        verify(assetMapper).selectMonthlyPeriodSummaryByPeriod(10L, "all");
    }

    @Test
    void sumMonthlyPeriodByPeriod_過去一年間_Mapperが呼ばれる() {
        when(assetMapper.selectMonthlyPeriodSummaryByPeriod(10L, "last_year")).thenReturn(java.util.List.of());

        var result = assetService.sumMonthlyPeriodByPeriod(10L, "last_year");

        assertThat(result).isNotNull();
        verify(assetMapper).selectMonthlyPeriodSummaryByPeriod(10L, "last_year");
    }

    @Test
    void sumMonthlyPeriodByPeriod_不正なperiod_IllegalArgumentExceptionをスロー() {
        assertThrows(
            IllegalArgumentException.class,
            () -> assetService.sumMonthlyPeriodByPeriod(10L, "invalid")
        );
    }

    @Test
    void create_正常系_insertが1回呼ばれる() {
        Asset asset = asset(null, 10L);

        assetService.create(asset);

        verify(assetMapper, times(1)).insert(asset);
    }

    @Test
    void update_自分の資産_正常に更新できる() {
        Asset existing = asset(1L, 10L);
        Asset updated = asset(1L, 10L);
        when(assetMapper.selectByIdAndUserId(1L, 10L)).thenReturn(existing);

        assetService.update(updated);

        verify(assetMapper).update(updated);
    }

    @Test
    void update_他ユーザーの資産_ResourceNotFoundExceptionをスロー() {
        when(assetMapper.selectByIdAndUserId(1L, 99L)).thenReturn(null);
        Asset asset = asset(1L, 99L);

        assertThrows(
            ResourceNotFoundException.class,
            () -> assetService.update(asset)
        );
        verify(assetMapper, never()).update(any());
    }

    @Test
    void sumByUserIdAndPeriod_全期間_Mapperが呼ばれる() {
        when(assetMapper.sumAmountByUserIdAndPeriod(10L, "all")).thenReturn(BigDecimal.valueOf(500000));

        BigDecimal result = assetService.sumByUserIdAndPeriod(10L, "all");

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(500000));
        verify(assetMapper).sumAmountByUserIdAndPeriod(10L, "all");
    }

    @Test
    void sumByUserIdAndPeriod_過去一年間_Mapperが呼ばれる() {
        when(assetMapper.sumAmountByUserIdAndPeriod(10L, "last_year")).thenReturn(BigDecimal.valueOf(200000));

        BigDecimal result = assetService.sumByUserIdAndPeriod(10L, "last_year");

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(200000));
        verify(assetMapper).sumAmountByUserIdAndPeriod(10L, "last_year");
    }

    @Test
    void sumByUserIdAndPeriod_不正なperiod_IllegalArgumentExceptionをスロー() {
        assertThrows(
            IllegalArgumentException.class,
            () -> assetService.sumByUserIdAndPeriod(10L, "invalid")
        );
    }

    @Test
    void sumByUserIdAndPeriod_資産なし_BigDecimalZeroを返す() {
        when(assetMapper.sumAmountByUserIdAndPeriod(10L, "all")).thenReturn(null);

        BigDecimal result = assetService.sumByUserIdAndPeriod(10L, "all");

        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void sumByCategoryAndPeriod_全期間_Mapperが呼ばれる() {
        when(assetMapper.selectCategorySummaryByPeriod(10L, "all")).thenReturn(java.util.List.of());

        var result = assetService.sumByCategoryAndPeriod(10L, "all");

        assertThat(result).isNotNull();
        verify(assetMapper).selectCategorySummaryByPeriod(10L, "all");
    }

    @Test
    void sumByCategoryAndPeriod_過去一年間_Mapperが呼ばれる() {
        when(assetMapper.selectCategorySummaryByPeriod(10L, "last_year")).thenReturn(java.util.List.of());

        var result = assetService.sumByCategoryAndPeriod(10L, "last_year");

        assertThat(result).isNotNull();
        verify(assetMapper).selectCategorySummaryByPeriod(10L, "last_year");
    }

    @Test
    void sumByCategoryAndPeriod_不正なperiod_IllegalArgumentExceptionをスロー() {
        assertThrows(
            IllegalArgumentException.class,
            () -> assetService.sumByCategoryAndPeriod(10L, "invalid")
        );
    }

    @Test
    void sumByMonthAndPeriod_全期間_Mapperが呼ばれる() {
        when(assetMapper.selectMonthlyTotalsByPeriod(10L, "all")).thenReturn(java.util.List.of());

        var result = assetService.sumByMonthAndPeriod(10L, "all");

        assertThat(result).isNotNull();
        verify(assetMapper).selectMonthlyTotalsByPeriod(10L, "all");
    }

    @Test
    void sumByMonthAndPeriod_過去一年間_Mapperが呼ばれる() {
        when(assetMapper.selectMonthlyTotalsByPeriod(10L, "last_year")).thenReturn(java.util.List.of());

        var result = assetService.sumByMonthAndPeriod(10L, "last_year");

        assertThat(result).isNotNull();
        verify(assetMapper).selectMonthlyTotalsByPeriod(10L, "last_year");
    }

    @Test
    void sumByMonthAndPeriod_不正なperiod_IllegalArgumentExceptionをスロー() {
        assertThrows(
            IllegalArgumentException.class,
            () -> assetService.sumByMonthAndPeriod(10L, "invalid")
        );
    }

    @Test
    void sumLatestMonthByUserId_データあり_最新月の合計を返す() {
        when(assetMapper.sumAmountLatestMonth(10L)).thenReturn(BigDecimal.valueOf(300000));

        BigDecimal result = assetService.sumLatestMonthByUserId(10L);

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(300000));
        verify(assetMapper).sumAmountLatestMonth(10L);
    }

    @Test
    void sumLatestMonthByUserId_データなし_BigDecimalZeroを返す() {
        when(assetMapper.sumAmountLatestMonth(10L)).thenReturn(null);

        BigDecimal result = assetService.sumLatestMonthByUserId(10L);

        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void findLatestRecordedDate_データあり_最新日を返す() {
        LocalDate expected = LocalDate.of(2026, 5, 1);
        when(assetMapper.selectLatestRecordedDate(10L)).thenReturn(expected);

        LocalDate result = assetService.findLatestRecordedDate(10L);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void findLatestRecordedDate_データなし_nullを返す() {
        when(assetMapper.selectLatestRecordedDate(10L)).thenReturn(null);

        LocalDate result = assetService.findLatestRecordedDate(10L);

        assertThat(result).isNull();
    }

    @Test
    void sumCategoryLatestMonthByUserId_正常系_Mapperが呼ばれる() {
        when(assetMapper.selectCategoryLatestMonth(10L)).thenReturn(java.util.List.of());

        var result = assetService.sumCategoryLatestMonthByUserId(10L);

        assertThat(result).isNotNull();
        verify(assetMapper).selectCategoryLatestMonth(10L);
    }

    private Asset asset(Long id, Long userId) {
        Asset a = new Asset();
        a.setId(id);
        a.setUserId(userId);
        a.setAmount(BigDecimal.valueOf(100000));
        a.setCategory("現金");
        a.setRecordedDate(LocalDate.now());
        return a;
    }
}
