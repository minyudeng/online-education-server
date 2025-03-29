package net.dmy.userserver.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dmy
 * @date 2025−03−26
 */
@RestController
@RequestMapping("/user")
public class TsetController {

	@RequestMapping("/test")
	public ResponseEntity<String> tset() {
		return ResponseEntity.ok("user-server");
	}

}