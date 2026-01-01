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
package com.farsunset.lvxin.mvc.controller.api;

import com.farsunset.lvxin.cim.push.MomentMessagePusher;
import com.farsunset.lvxin.model.Comment;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.CommentService;
import com.farsunset.lvxin.service.MessageService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.PageCompat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/comment")
public class APICommentController {

	@Resource
	private MomentMessagePusher momentMessagePusher;
	
	@Resource
	private CommentService commentService;

	@Resource
	private MessageService messageService;

	@PostMapping(value = "")
	public BaseResult publish(@TokenAccount String account, Comment comment,String author) {

		comment.setAccount(account);
		commentService.add(comment);

		momentMessagePusher.notifyCommentMessage(author, comment);

		return BaseResult.makeData(comment);
	}

	@PostMapping(value = "/praise")
	public BaseResult praise(@TokenAccount String account, long targetId, String author) {
		Comment comment = new Comment();
		comment.setAccount(account);
		comment.setTargetId(targetId);
		comment.setType(Comment.ACTION_2);
		commentService.add(comment);

		momentMessagePusher.notifyPraiseMessage(author, comment);

		return BaseResult.makeData(comment);
	}

	@GetMapping(value = "/list/{targetId}/{currentPage}")
	public BaseResult list(@PathVariable long  targetId, @PathVariable int currentPage) {

		Comment comment = new Comment();
		comment.setTargetId(targetId);
		Pageable pageable = PageRequest.of(currentPage, Constants.API_PAGE_SIZE, Sort.by(Sort.Order.desc("timestamp")));
		Page<Comment> page = this.commentService.queryByPage(comment, pageable);

		return PageCompat.transform(page);
	}

	@DeleteMapping(value = "/{id}/{author}")
	public BaseResult delete(@PathVariable String author, @TokenAccount String account, @PathVariable long id) {

		Comment comment = new Comment();
		comment.setAccount(account);
		comment.setId(id);

		commentService.delete(comment);
		messageService.deleteCommentRemind(account, author, id);
		momentMessagePusher.notifyDeleteComment(author, comment);
		return BaseResult.make();
	}

}
