package com.zumaiji.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zumaiji.entity.Member;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}
