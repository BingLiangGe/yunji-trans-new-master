/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ***************************************************************************************
 *                                                                                     *
 *                        Website : http://www.farsunset.com                           *
 *                                                                                     *
 ***************************************************************************************
 */
package com.farsunset.lvxin.service.impl;

import com.farsunset.lvxin.model.Tag;
import com.farsunset.lvxin.repository.TagRepository;
import com.farsunset.lvxin.service.TagService;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TagServiceImpl implements TagService {

	@Resource
	private TagRepository tagRepository;


	@Override
	public void save(Tag tag) {
		tagRepository.save(tag);
	}

	@Override
	public List<Tag> queryList(String source) {
		Tag tag = new Tag();
		tag.setSource(source);
		return tagRepository.findAll(Example.of(tag));
	}


	@Override
	public void delete(long id) {
		tagRepository.deleteById(id);
	}


	@Override
	public void remove(long id, List<String> removeList) {
		Tag tag = tagRepository.findById(id).orElse(null);
		if (tag != null){
			tag.delAccountList(removeList);
			tagRepository.updateAccount(id,tag.getAccount());
		}
	}


	@Override
	public void add(long id, List<String> addList) {
		Tag tag = tagRepository.findById(id).orElse(null);
		if (tag != null){
			tag.addAccountList(addList);
			tagRepository.updateAccount(id,tag.getAccount());
		}
	}


	@Override
	public void update(Tag tag) {
		tagRepository.updateName(tag.getId(),tag.getName());
	}

	 
}
