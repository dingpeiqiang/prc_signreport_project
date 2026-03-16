package com.prc.signreport.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.prc.signreport.entity.TariffFiling;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 资费备案 Mapper 接口
 * Tariff Filing Mapper
 */
@Mapper
public interface TariffFilingMapper extends BaseMapper<TariffFiling> {

    /**
     * 根据业务编号查询
     */
    @Select("SELECT * FROM tariff_filing WHERE business_code = #{businessCode} AND deleted = 0")
    TariffFiling selectByBusinessCode(@Param("businessCode") String businessCode);

    /**
     * 查询待审核的备案
     */
    @Select("SELECT * FROM tariff_filing WHERE filing_status = 1 AND deleted = 0 ORDER BY create_time DESC")
    List<TariffFiling> selectPendingAudit();

    /**
     * 查询已发布的备案
     */
    @Select("SELECT * FROM tariff_filing WHERE filing_status = 4 AND deleted = 0 ORDER BY create_time DESC")
    List<TariffFiling> selectPublished();

    /**
     * 根据资费类型查询
     */
    @Select("SELECT * FROM tariff_filing WHERE tariff_type = #{tariffType} AND deleted = 0 AND filing_status = 4")
    List<TariffFiling> selectByTariffType(@Param("tariffType") Integer tariffType);

    /**
     * 智能推荐 - 查询相似的资费备案
     */
    @Select("SELECT * FROM tariff_filing WHERE tariff_name LIKE CONCAT('%', #{keyword}, '%') " +
            "AND deleted = 0 AND filing_status = 4 ORDER BY create_time DESC LIMIT 10")
    List<TariffFiling> selectSimilarTariffs(@Param("keyword") String keyword);
}
