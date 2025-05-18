package net.dmy.paymentserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.paymentserver.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

}