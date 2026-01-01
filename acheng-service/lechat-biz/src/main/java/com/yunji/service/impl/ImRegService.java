package com.yunji.service.impl;

import com.yunji.common.base.BaseService;
import com.yunji.common.exception.BindApiException;
import com.yunji.dto.ImUserDto;
import com.yunji.dto.SearchDto;
import com.yunji.enums.ImResultEnum;
import com.yunji.mapper.ImRegMapper;
import com.yunji.model.ImReg;
import com.yunji.service.IMService;
import com.yunji.vo.ImRegVo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@AllArgsConstructor
public class ImRegService extends BaseService {

    private ImRegMapper imRegMapper;
    @Autowired
    private IMService imService;

    public int deleteByPrimaryKey(Integer id) {
        return imRegMapper.deleteByPrimaryKey(id);
    }

    public int insert(ImReg record) {
        return imRegMapper.insert(record);
    }

    public int insertSelective(ImReg record) {
        return imRegMapper.insertSelective(record);
    }

    public ImReg selectByPrimaryKey(Integer id) {
        return imRegMapper.selectByPrimaryKey(id);
    }

    public int updateByPrimaryKeySelective(ImReg record) {
        return imRegMapper.updateByPrimaryKeySelective(record);
    }

    public int updateByPrimaryKey(ImReg record) {
        return imRegMapper.updateByPrimaryKey(record);
    }

    public ImReg selectByMemberUuid(String memberUuid) {
        return imRegMapper.selectByMemberUuid(memberUuid);
    }

    public ImRegVo registerImUser(String memberUid) {
        //查询数据库是否存在，存在返回
        ImReg imReg = imRegMapper.selectByMemberUuid(memberUid);
        if (imReg == null) {
            //不存在就调用ImReg
            ImRegVo regVo = imService.registerImUser(memberUid);
            ImReg record = new ImReg();
            record.setMemberUuid(memberUid);

            if (regVo.getCode() == 200) {
                record.setAccId(regVo.getInfo().getAccid());
                record.setToken(regVo.getInfo().getToken());
                int count = this.insertSelective(record);
                if (count > 0) {

                    return regVo;
                } else {
                    log.error("注册失败code={}message={},", ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                    throw new BindApiException(ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                }
            } else {

                ImRegVo reset = imService.resetImUserToken(memberUid);
                if (reset.getCode() == 200) {
                    record.setAccId(reset.getInfo().getAccid());
                    record.setToken(reset.getInfo().getToken());
                    int count = this.insertSelective(record);
                    if (count > 0) {
                        return reset;
                    } else {
                        log.error("注册失败code={}message={},", ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                        throw new BindApiException(ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());


                    }
                } else {
                    log.error("云信注册失败code={}", reset.getCode());
                    throw new BindApiException(reset.getCode(), "云信注册失败");
                }
            }
        } else {
            log.error("重复注册code={},message={}", ImResultEnum.REGISTER_REPEAT.getCode(), ImResultEnum.REGISTER_REPEAT.getMessage());
            throw new BindApiException(ImResultEnum.REGISTER_REPEAT.getCode(), ImResultEnum.REGISTER_REPEAT.getMessage());
        }


    }

    public ImRegVo registerImUser(String memberUid, String name, String icon) {
        //查询数据库是否存在，存在返回
        ImReg imReg = imRegMapper.selectByMemberUuid(memberUid);
        if (imReg == null) {
            //不存在就调用ImReg
            ImRegVo regVo = imService.registerImUser(memberUid);
            ImReg record = new ImReg();
            record.setMemberUuid(memberUid);
            record.setName(name);
            record.setIcon(icon);
            if (regVo.getCode() == 200) {
                record.setAccId(regVo.getInfo().getAccid());
                record.setToken(regVo.getInfo().getToken());
                int count = this.insertSelective(record);
                if (count > 0) {

                    return regVo;
                } else {
                    log.error("注册失败code={}message={},", ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                    throw new BindApiException(ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                }
            } else {

                ImRegVo reset = imService.resetImUserToken(memberUid);
                if (reset.getCode() == 200) {
                    record.setAccId(reset.getInfo().getAccid());
                    record.setToken(reset.getInfo().getToken());
                    int count = this.insertSelective(record);
                    if (count > 0) {
                        return reset;
                    } else {
                        log.error("注册失败code={}message={},", ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                        throw new BindApiException(ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());


                    }
                } else {
                    log.error("云信注册失败code={}", reset.getCode());
                    throw new BindApiException(reset.getCode(), "云信注册失败");
                }
            }
        } else {
            log.error("重复注册code={},message={}", ImResultEnum.REGISTER_REPEAT.getCode(), ImResultEnum.REGISTER_REPEAT.getMessage());
            throw new BindApiException(ImResultEnum.REGISTER_REPEAT.getCode(), ImResultEnum.REGISTER_REPEAT.getMessage());
        }


    }

    public ImRegVo registerImUser(ImUserDto dto) {
        //查询数据库是否存在，存在返回
        ImReg imReg = imRegMapper.selectByMemberUuid(dto.getMemberUid());
        if (imReg == null) {
            //不存在就调用ImReg
            ImRegVo regVo = imService.registerImUser(dto);
            ImReg record = new ImReg();
            BeanUtils.copyProperties(dto, record);
            record.setMemberUuid(dto.getMemberUid());
            if (regVo.getCode() == 200) {
                record.setAccId(regVo.getInfo().getAccid());
                record.setToken(regVo.getInfo().getToken());
                int count = this.insertSelective(record);
                if (count > 0) {

                    return regVo;
                } else {
                    log.error("注册失败code={}message={},", ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                    throw new BindApiException(ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                }
            } else {

                ImRegVo reset = imService.resetImUserToken(dto.getMemberUid());
                if (reset.getCode() == 200) {
                    record.setAccId(reset.getInfo().getAccid());
                    record.setToken(reset.getInfo().getToken());
                    int count = this.insertSelective(record);
                    if (count > 0) {
                        return reset;
                    } else {
                        log.error("注册失败code={}message={},", ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());
                        throw new BindApiException(ImResultEnum.REGISTER_ERROR.getCode(), ImResultEnum.REGISTER_ERROR.getMessage());

                    }
                } else {
                    log.error("云信注册失败code={}", reset.getCode());
                    throw new BindApiException(reset.getCode(), "云信注册失败");
                }
            }
        } else {
            log.error("重复注册code={},message={}", ImResultEnum.REGISTER_REPEAT.getCode(), ImResultEnum.REGISTER_REPEAT.getMessage());
            throw new BindApiException(ImResultEnum.REGISTER_REPEAT.getCode(), ImResultEnum.REGISTER_REPEAT.getMessage());
        }


    }

    public List<ImReg> searchAddFriend(SearchDto dto) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("startNo", (dto.getPageNo() - 1) * dto.getPageSize());
        map.put("pageSize", dto.getPageSize() + 1);
        map.put("searchName", dto.getSearchName());
        List<ImReg> imRegList = imRegMapper.searchByIdAndNameAndMobile(map);

        return imRegList;
    }

    public Map<String, Object> listToMap(List<ImReg> list, Integer pageSize) {

        Map<String, Object> map = new HashMap<String, Object>();
        Integer isEnd = 1;
        if (null != list && list.size() == (pageSize + 1)) {
            isEnd = 0;
            List<ImReg> returnList = list.subList(0,
                    list.size() > pageSize ? pageSize : list.size());
            map.put("isEnd", isEnd);
            map.put("list", returnList);
        } else {
            if (list == null) {
                list = new ArrayList<ImReg>();
            }
            map.put("isEnd", isEnd);
            map.put("list", list);
        }

        return map;
    }

}