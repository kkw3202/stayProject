<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript" src="js/searchBar_header_bottom.js"></script>
<link rel="stylesheet" href="style/searchList.css"/>
<!-- 히든 -->
<div>
	<c:if test="${not empty wishes}">
		<c:forEach items="${wishes }" var="wish">
			<input type="hidden" value="${wish }" class="wishList">
		</c:forEach>
	</c:if>
</div>
<!-- 히든 -->

<section>
	<div class="contaier">
		<div class="page_top">
			<%-- 검색 결과 옆에 개수 바로 오도록 수정 (26년 12월 22일) --%>
			<h2>
				숙소 검색 결과
				<span id="search_cnt_prt">(${count}개)</span>
			</h2>
			<div class="search_btn_wrap">  <%-- 버튼 위치 수정함 --%>
				<button type="button" class="search_btn ${orderBy == 'most' || empty orderBy ? 'now_selected' : '' }"
					onclick="location.href='searchingListProc.do?orderBy=most&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}&minPrice=${minPrice}&maxPrice=${maxPrice}&capacity=${capacity}&facility=${facility}'">
					인기 많은순
				</button>
	
				<button type="button" class="search_btn ${orderBy == 'LPrice' ? 'now_selected' : '' }"
					onclick="location.href='searchingListProc.do?orderBy=LPrice&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}&minPrice=${minPrice}&maxPrice=${maxPrice}&capacity=${capacity}&facility=${facility}'">
					가격 낮은순
				</button>
	
				<button type="button" class="search_btn ${orderBy == 'HRating' ? 'now_selected' : '' }"
					onclick="location.href='searchingListProc.do?orderBy=HRating&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}&minPrice=${minPrice}&maxPrice=${maxPrice}&capacity=${capacity}&facility=${facility}'">
					평점 높은순
				</button>
			</div>
		</div>	
		<div class="search_filter" >
			<p>상세 필터</p> <%-- 상세 필터로 변경(26년 12월 22일) --%>
			<ul class="filterList">
				<li class="search_filter_room_price_container">
				<h6>가격<span>(1박 기준)</span></h6>
					<div class="search_filter_room_capacity_wrap">
						<input type="number" id="minPrice" value="${minPrice}" placeholder="최소 가격">
						<span>~</span>
						<input type="number" id="maxPrice" value="${maxPrice}" placeholder="최대 가격">
					</div>
				</li>			
				<li class="search_filter_room_capacity_container">
					<h6>적정 인원</h6>
					<div class="search_filter_room_capacity_wrap">
						<label for="search_filter_room_capacity0">
							<input type="radio" id="search_filter_room_capacity0" value="" name="capacity" onclick="doFilterSearch()" class="filter_room_capacity" ${empty capacity ? 'checked' : ''}>
							전체
						</label>
					</div>
					<div class="search_filter_room_capacity_wrap">
						<label for="search_filter_room_capacity2">
							<input type="radio" id="search_filter_room_capacity2" value="2" name="capacity" onclick="doFilterSearch()" class="filter_room_capacity" ${capacity == '2' ? 'checked' : ''}>
							2인~
						</label>
					</div>
					<div class="search_filter_room_capacity_wrap">
						<label for="search_filter_room_capacity4">					
							<input type="radio" id="search_filter_room_capacity4" value="4" name="capacity" onclick="doFilterSearch()" class="filter_room_capacity" ${capacity == '4' ? 'checked' : ''}>
							4인~
						</label>
					</div>
					<div class="search_filter_room_capacity_wrap">
						<label for="search_filter_room_capacity6">				
							<input type="radio" id="search_filter_room_capacity6" value="6" name="capacity" onclick="doFilterSearch()" class="filter_room_capacity" ${capacity == '6' ? 'checked' : ''}>
							6인~
						</label>			
					</div>
				</li>
				<li class="search_filter_acc_facility_container">
					<h6>부대시설</h6>
					<div class="search_filter_acc_facility_container">
						<input type="text" id="search_filter_acc_facility" value="${facility}" placeholder="검색어를 입력하세요.">
						<button type="button" onclick="doFilterSearch()">검색</button>
					</div>
				</li>
			</ul>
		</div>
		<c:if test="${not empty sa_arr }">
			<div class="search_wrap">
				<c:set var="cnt_item" value="0"></c:set>
				<c:set var="wishes" value="${wishes }"></c:set>
				<c:forEach var="sa_arr" items="${sa_arr }" >
					<div class="search_acc_card">
						<input type="hidden" value="${sa_arr.min_room_capacity }" name="min_room_capacity">
						<input type="hidden" value="${sa_arr.max_room_capacity }" name="max_room_capacity">
						<input type="hidden" value="${sa_arr.acc_facility }" name="acc_facility">
						<input type="hidden" value="${sa_arr.prt_room_price }" name="room_price">	
						<div class="acc_card_left">
							<%-- 숙소 사진 클릭해도 이동으로 변경 (26년 12월 22일) --%>
							<a href = "accInfoProc.do?acc_code=${sa_arr.acc_code}&book_checkin_date=${book_checkin_date }&book_checkout_date=${book_checkout_date }">
								<img alt="${sa_arr.acc_name }전경 이미지" src="${sa_arr.acc_img }">
							</a>
						</div>
						<div class="acc_card_middle">
							<ul class="acc_card_right_top">
								<li class="acc_type">${sa_arr.acc_type }</li>
								<%-- 숙소 이름 클릭해도 이동으로 변경 (26년 12월 22일) --%>
								<li class="acc_name">
									<a href = "accInfoProc.do?acc_code=${sa_arr.acc_code}&book_checkin_date=${book_checkin_date }&book_checkout_date=${book_checkout_date }">
										${sa_arr.acc_name }
									</a>	
								</li>
								<li class="city_name">${sa_arr.city_name }</li>
								<li class="avg_rating">${sa_arr.prt_avg_rating } <span>(${sa_arr.cnt_reviews }명)</span></li>
								
								<%-- 찜하기 수정버전(찜추가/삭제 중복 방지) --%>
								<li class="wish_btn">
									<input type="hidden" value="${sa_arr.acc_code}" class="num_cnt">
									<button type="button" onclick="${empty sessionScope.user_email ? 'pleasJoin();' : 'toggleWish(this, ' += sa_arr.acc_code += ');'}"></button> <!-- 찜 추가/해제 버튼 -->
								</li>
									<li class="acc_facility">
										<div>
										<%-- 수정 (fac으로 변경 - 26년 12월 21일 (var명 중복) --%>
										<c:forTokens items="${sa_arr.acc_facility }" delims="/" var="fac">
											<span>${fac }</span>
										</c:forTokens>
										</div>
									</li>
							</ul>
							<ul class="acc_card_right">
								<li class="room_price">${sa_arr.prt_room_price }</li>
								<li class="info_link_btn"><button type="button" onclick="location.href='accInfoProc.do?acc_code=${sa_arr.acc_code}&book_checkin_date=${book_checkin_date }&book_checkout_date=${book_checkout_date }'">객실 보기</button></li> <!-- 객실 보기 버튼 -->
							</ul>
						</div>
					</div>
					<input type="hidden" value="${cnt_item =  cnt_item+1}">
				</c:forEach>
			</div>
			
			<%-- 페이징 부분 --%>
			<div class="paging">
				<%-- 처음 버튼 --%>
				<c:if test="${startPage > pageBlock}">
					<input type="button" onclick="pageBtnFirst()" value="처음"/>
				</c:if>
	
				<%-- 이전 버튼 --%>
				<c:if test="${startPage > pageBlock}">
					<input type="button" onclick="pageBtn1(${startPage}, ${pageBlock})" value="이전"/>
				</c:if>
	
				<%-- 페이지 번호 --%>
				<c:forEach var="i" begin="${startPage}" end="${endPage}">
					<c:choose>
						<c:when test="${i == pageNum}">
							<input class="currentPage_btn" type="button" onclick="pageBtn2(${i})" value="${i}"/>
						</c:when>
						<c:otherwise>
							<input type="button" onclick="pageBtn2(${i})" value="${i}"/>
						</c:otherwise>
					</c:choose>
				</c:forEach>
	
				<%-- 다음 버튼 --%>
				<c:if test="${endPage < pageCount}">
					<input type="button" onclick="pageBtn3(${startPage}, ${pageBlock})" value="다음"/>
				</c:if>
	
				<%-- 끝 버튼 --%>
				<c:if test="${endPage < pageCount}">
					<input type="button" onclick="pageBtnEnd(${pageCount})" value="끝"/>
				</c:if>
			</div>
		</c:if>
		<c:if test="${empty sa_arr }">
			<div class="not_to_search">
				<p>검색 결과가 없습니다.</p>
			</div>
		</c:if>
		<input type="hidden" value="${cnt_item}" id="search_cnt">
	</div>
</section>
<script type="text/javascript" defer="defer">
	let wishList = document.querySelectorAll(".wishList");
	let num_cnts = document.querySelectorAll(".wish_btn .num_cnt");
	let wish_btns = document.querySelectorAll(".wish_btn button");

	num_cnts.forEach((item, index) => {
		wishList.forEach((is_equle) =>{
			if(item.value == is_equle.value){
				wish_btns[index].classList.add("wished");
				
				return;
			}
		});
	});



	let search_cnt = document.getElementById("search_cnt");
	let search_cnt_prt = document.getElementById("search_cnt_prt");
	// search_cnt_prt.innerText = search_cnt.value + "개";
	
	function pleasJoin(){
		alert("찜 기능은 로그인 후 이용 가능합니다");
		location.href = "index.jsp?section=user/loginForm.jsp";
	}
	
	// 찜 추가 / 해제 함수
	function toggleWish(btn, acc_code) {
		if (btn.classList.contains("wished")) {
			if (confirm("찜을 해제하시겠습니까?") == false) {
				return;
			}
		}
		location.href = "wishListAddcon.do?acc_code=" + acc_code
				+ "&accList=accList"  // 숙소목록에서 이동하였다는 표시 넘김
				+ "&book_checkin_date=${book_checkin_date}"
				+ "&book_checkout_date=${book_checkout_date}"
				+ "&city_name=${city_name}"
				+ "&acc_type=${acc_type}"
				+ "&acc_name=${acc_name}"
				+ "&orderBy=${orderBy}";
	}
	
	// 아래 두 함수 사용하지 않아서 주석처리함(26년 12월 21일 - 필터기능을 searchingListProc에서 담당)
	/* function filtering_room_capacity(){
		let cards = document.querySelectorAll(".search_acc_card");
		let targetCapacitys = document.querySelector("input[name='filter_room_capacity']:checked");
		let targetCapacity = targetCapacitys ? targetCapacitys.value : "";
		
		cards.forEach((item)=> {
			let max = item.querySelector('input[name="max_room_capacity"]');
			let min = item.querySelector('input[name="min_room_capacity"]');
			
			if(targetCapacity > max.value){
				item.classList.add("noShow");
				
			}
		});
	}
	function filtering_acc_facility(){
		let filter_acc_facility = document.getElementById("search_filter_acc_facility");
		let cards = document.querySelectorAll(".search_acc_card");
		let facility = filter_acc_facility.value;
		
		
		
		cards.forEach((item)=> {
			let one_facility = item.querySelector('input[name="acc_facility"]');
			
			if(!one_facility.value.includes(facility)){  //  여기 에러남. 위의 값 못받아오는듯 함!
				item.classList.add("noShow");
			}
		});
	} */
	
	// 좌측 필터 검색 버튼 클릭 시 실행
	function doFilterSearch() {
		let minPrice = document.getElementById("minPrice").value;
		let maxPrice = document.getElementById("maxPrice").value;
		let facility = document.getElementById("search_filter_acc_facility").value;

		let checkedCap = document.querySelector("input[name='capacity']:checked");
		let capacity = "";
		if(checkedCap != null) {
			capacity = checkedCap.value;
		}

		location.href = "searchingListProc.do?"
			+ "selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}"
			+ "&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}"
			+ "&orderBy=${orderBy}"
			+ "&minPrice=" + minPrice
			+ "&maxPrice=" + maxPrice
			+ "&capacity=" + capacity
			+ "&facility=" + facility;
	}
	
	// 페이징 버튼 메소드
	// 처음 버튼
	function pageBtnFirst() {
		location.href = "searchingListProc.do?pageNum=1"
			+ "&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}"
			+ "&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}"
			+ "&orderBy=${orderBy}"
			+ "&minPrice=${minPrice}&maxPrice=${maxPrice}"
			+ "&capacity=${capacity}&facility=${facility}";
	}

	// 이전 버튼
	function pageBtn1(startPage, pageBlock) {
		location.href = "searchingListProc.do?pageNum=" + (startPage - pageBlock)
			+ "&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}"
			+ "&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}"
			+ "&orderBy=${orderBy}"
			+ "&minPrice=${minPrice}&maxPrice=${maxPrice}"
			+ "&capacity=${capacity}&facility=${facility}";
	}

	// 페이지 번호 버튼
	function pageBtn2(i) {
		location.href = "searchingListProc.do?pageNum=" + i
			+ "&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}"
			+ "&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}"
			+ "&orderBy=${orderBy}"
			+ "&minPrice=${minPrice}&maxPrice=${maxPrice}"
			+ "&capacity=${capacity}&facility=${facility}";
	}

	// 다음 버튼
	function pageBtn3(startPage, pageBlock) {
		location.href = "searchingListProc.do?pageNum=" + (startPage + pageBlock)
			+ "&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}"
			+ "&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}"
			+ "&orderBy=${orderBy}"
			+ "&minPrice=${minPrice}&maxPrice=${maxPrice}"
			+ "&capacity=${capacity}&facility=${facility}";
	}

	// 끝 버튼
	function pageBtnEnd(pageCount) {
		location.href = "searchingListProc.do?pageNum=" + pageCount
			+ "&selectedDays=${book_checkin_date}&selectedDays=${book_checkout_date}"
			+ "&city_name=${city_name}&acc_type=${acc_type}&acc_name=${acc_name}"
			+ "&orderBy=${orderBy}"
			+ "&minPrice=${minPrice}&maxPrice=${maxPrice}"
			+ "&capacity=${capacity}&facility=${facility}";
	}
</script>