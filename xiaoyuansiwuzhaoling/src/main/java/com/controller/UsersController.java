package com.controller;


import java.util.Arrays;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.UsersEntity;
import com.service.TokenService;
import com.utils.MPUtil;
import com.utils.PageUtils;
import com.utils.R;

/**
 * 用户相关控制器类，处理用户登录、注册、信息管理等操作
 */
@RequestMapping("users")
@RestController
public class UsersController {

	@Autowired
	private UsersService usersService;

	@Autowired
	private TokenService tokenService;

	/**
	 * 用户登录接口
	 * @param username 用户名
	 * @param password 密码
	 * @param captcha 验证码（未使用）
	 * @param request HTTP请求对象
	 * @return 返回登录结果，包含token、角色和用户ID等信息
	 */
	@IgnoreAuth
	@PostMapping(value = "/login")
	public R login(String username, String password, String captcha, HttpServletRequest request) {
		UsersEntity user = usersService.selectOne(new EntityWrapper<UsersEntity>().eq("username", username));
		if(user==null || !user.getPassword().equals(password)) {
			return R.error("账号或密码不正确");
		}
		String token = tokenService.generateToken(user.getId(),username, "users", user.getRole());
		R r = R.ok();
		r.put("token", token);
		r.put("role",user.getRole());
		r.put("userId",user.getId());
		return r;
	}

	/**
	 * 用户注册接口
	 * @param user 用户实体对象，包含用户名、密码等信息
	 * @return 返回注册结果
	 */
	@IgnoreAuth
	@PostMapping(value = "/register")
	public R register(@RequestBody UsersEntity user){
//    	ValidatorUtils.validateEntity(user);
		if(usersService.selectOne(new EntityWrapper<UsersEntity>().eq("username", user.getUsername())) !=null) {
			return R.error("用户已存在");
		}
		usersService.insert(user);
		return R.ok();
	}

	/**
	 * 用户退出登录接口
	 * @param request HTTP请求对象
	 * @return 返回退出结果
	 */
	@GetMapping(value = "logout")
	public R logout(HttpServletRequest request) {
		request.getSession().invalidate();
		return R.ok("退出成功");
	}

	/**
	 * 重置用户密码为默认密码"123456"
	 * @param username 用户名
	 * @param request HTTP请求对象
	 * @return 返回密码重置结果
	 */
	@IgnoreAuth
	@RequestMapping(value = "/resetPass")
	public R resetPass(String username, HttpServletRequest request){
		UsersEntity user = usersService.selectOne(new EntityWrapper<UsersEntity>().eq("username", username));
		if(user==null) {
			return R.error("账号不存在");
		}
		user.setPassword("123456");
		usersService.update(user,null);
		return R.ok("密码已重置为：123456");
	}

	/**
	 * 分页查询用户列表
	 * @param params 查询参数map，包含分页和搜索条件
	 * @param user 用户查询条件对象
	 * @return 返回分页查询结果
	 */
	@RequestMapping("/page")
	public R page(@RequestParam Map<String, Object> params,UsersEntity user){
		EntityWrapper<UsersEntity> ew = new EntityWrapper<UsersEntity>();
		PageUtils page = usersService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.allLike(ew, user), params), params));
		return R.ok().put("data", page);
	}

	/**
	 * 查询用户列表（不分页）
	 * @param user 用户查询条件对象
	 * @return 返回用户列表数据
	 */
	@RequestMapping("/list")
	public R list( UsersEntity user){
		EntityWrapper<UsersEntity> ew = new EntityWrapper<UsersEntity>();
		ew.allEq(MPUtil.allEQMapPre( user, "user"));
		return R.ok().put("data", usersService.selectListView(ew));
	}

	/**
	 * 根据ID获取用户详细信息
	 * @param id 用户ID
	 * @return 返回用户详细信息
	 */
	@RequestMapping("/info/{id}")
	public R info(@PathVariable("id") String id){
		UsersEntity user = usersService.selectById(id);
		return R.ok().put("data", user);
	}

	/**
	 * 获取当前登录用户的信息
	 * @param request HTTP请求对象，用于获取session中的用户信息
	 * @return 返回当前用户信息
	 */
	@RequestMapping("/session")
	public R getCurrUser(HttpServletRequest request){
		Integer id = (Integer)request.getSession().getAttribute("userId");
		UsersEntity user = usersService.selectById(id);
		return R.ok().put("data", user);
	}

	/**
	 * 保存新用户信息（管理员操作）
	 * @param user 用户实体对象
	 * @return 返回保存结果
	 */
	@PostMapping("/save")
	public R save(@RequestBody UsersEntity user){
//    	ValidatorUtils.validateEntity(user);
		if(usersService.selectOne(new EntityWrapper<UsersEntity>().eq("username", user.getUsername())) !=null) {
			return R.error("用户已存在");
		}
		user.setPassword("123456");
		usersService.insert(user);
		return R.ok();
	}

	/**
	 * 更新用户信息
	 * @param user 用户实体对象，包含要更新的信息
	 * @return 返回更新结果
	 */
	@RequestMapping("/update")
	public R update(@RequestBody UsersEntity user){
//        ValidatorUtils.validateEntity(user);
		usersService.updateById(user);//全部更新
		return R.ok();
	}

	/**
	 * 批量删除用户
	 * @param ids 要删除的用户ID数组
	 * @return 返回删除结果
	 */
	@RequestMapping("/delete")
	public R delete(@RequestBody Long[] ids){
		usersService.deleteBatchIds(Arrays.asList(ids));
		return R.ok();
	}
}

