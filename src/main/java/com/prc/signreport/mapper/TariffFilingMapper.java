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
 *
 * @author PRC
 */
@Mapper
public interface TariffFilingMapper extends BaseMapper<TariffFiling> {

    /**
     * 根据资费名称模糊查询
     */
    @Select("SELECT * FROM tariff_filing WHERE tariff_name LIKE CONCAT('%', #{name}, '%') AND deleted = 0")
    List<TariffFiling> selectByNameLike(@Param("name") String name);

    /**
     * 根据资费编码查询
     */
    @Select("SELECT * FROM tariff_filing WHERE tariff_code = #{code} AND deleted = 0")
    TariffFiling selectByCode(@Param("code") String code);

    /**
     * 查询同类型资费
     */
    @Select("SELECT * FROM tariff_filing WHERE tariff_type = #{type} AND deleted = 0 ORDER BY create_time DESC LIMIT #{limit}")
    List<TariffFiling> selectByType(@Param("type") Integer type, @Param("limit") Integer limit);

    /**
     * 查询待稽核的资费
     */
    @Select("SELECT * FROM tariff_filing WHERE audit_status = 0 OR audit_status = 1 AND deleted = 0")
    List<TariffFiling> selectPendingAudit();
}
