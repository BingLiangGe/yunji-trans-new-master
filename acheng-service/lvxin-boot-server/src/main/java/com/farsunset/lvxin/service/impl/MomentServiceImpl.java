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

import com.farsunset.lvxin.cim.push.MomentMessagePusher;
import com.farsunset.lvxin.model.Moment;
import com.farsunset.lvxin.model.message.bean.SNSImage;
import com.farsunset.lvxin.model.message.bean.SNSVideo;
import com.farsunset.lvxin.repository.CommentRepository;
import com.farsunset.lvxin.repository.MomentRepository;
import com.farsunset.lvxin.repository.specification.MomentSpecification;
import com.farsunset.lvxin.service.FileManagerService;
import com.farsunset.lvxin.service.MomentService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.JSONUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class MomentServiceImpl implements MomentService {

	@Resource
	private MomentRepository momentRepository;

	@Resource
	private CommentRepository commentRepository;

	@Resource
	private FileManagerService fileManagerServiceProxy;

	@Resource
	private MomentMessagePusher momentMessagePusher;


	@Override
	public void add(Moment moment) {

		moment.setTimestamp(System.currentTimeMillis());
		this.momentRepository.save(moment);

		momentMessagePusher.notifyPublishEvent(moment);
	}

	@Override
	public Page<Moment> queryByPage(Moment model, Pageable pageable) {
		return momentRepository.findAll(MomentSpecification.of(model), pageable);
	}


	@Override
	public void delete(long id) {

		commentRepository.deleteByTargetId(id);

		Moment moment = momentRepository.findById(id).orElse(null);
		if (moment == null) {
			return;
		}

		this.momentRepository.deleteById(id);

		momentMessagePusher.notifyDeleteEvent(moment);

		deleteFile(moment);
	}

	@Override
	public Page<Moment> queryByPage(String account, Pageable pageable) {

		Moment condition = new Moment();
		condition.setAccount(account);

		return momentRepository.findAll(MomentSpecification.of(condition), pageable);
	}

	@Override
	public Page<Moment> queryTimelineByPage(String account, Pageable pageable) {

		Page<Moment> page = momentRepository.queryTimelineByPage(account, pageable);
		for (Moment moment : page.getContent()) {
			moment.setCommentList(commentRepository.queryList(moment.getId()));
		}
		return page;
	}

	@Override
	public Moment queryById(long id) {
		Moment model = momentRepository.findById(id).orElse(null);
		if (model == null) {
			return null;
		}
		model.setCommentList(commentRepository.queryList(model.getId()));
		return model;
	}


	@Override
	public void deleteBatch(String account) {
		List<Moment> list = momentRepository.queryList(account);
		momentRepository.deleteByAccount(account);
		commentRepository.deleteByAccount(account);
		for (Moment moment : list) {
			deleteFile(moment);
		}

	}

	/**
	 * 删除相应的图片和视频文件
	 * @param moment
	 */
	private void deleteFile(Moment moment) {

		if (Objects.equals(moment.getType(), Moment.FORMAT_IMAGE)) {
			SNSImage image = JSONUtils.fromJson(moment.getContent(), SNSImage.class);
			fileManagerServiceProxy.delete(Constants.Bucket.MOMENT_SPACE,image.image);
			fileManagerServiceProxy.delete(Constants.Bucket.MOMENT_SPACE,image.thumb);
		}
		
		if (Objects.equals(moment.getType(), Moment.FORMAT_MULTI_IMAGE)) {

			List<SNSImage> snsImageList = JSONUtils.parseList(moment.getContent(),SNSImage.class);
			snsImageList.forEach(image -> {
				fileManagerServiceProxy.delete(Constants.Bucket.MOMENT_SPACE,image.image);
				fileManagerServiceProxy.delete(Constants.Bucket.MOMENT_SPACE,image.thumb);
			});
		}
		
		if (Objects.equals(moment.getType(), Moment.FORMAT_VIDEO)) {
			SNSVideo video = JSONUtils.fromJson(moment.getContent(), SNSVideo.class);
			fileManagerServiceProxy.delete(Constants.Bucket.MOMENT_SPACE,video.video);
			fileManagerServiceProxy.delete(Constants.Bucket.MOMENT_SPACE,video.image);
		}
	}
}
