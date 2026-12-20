package model.WishList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import DBPKG.Util;
import model.Handler.User_change;


public class WishListDAO {
	
	// 회원이 찜한 숙소의 코드를 리스트로 가져오는 메서드
	public ArrayList<Integer> getWishList(String user_email){
		Connection con = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		User_change uc = new User_change();
		int user_code = uc.email_to_code(user_email);
		
		ArrayList<Integer> result = new  ArrayList<Integer>();
		try {
			con = Util.getConnection();
			String sql = "select acc_code from wishlist where user_code=? order by acc_code asc";
			pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, user_code);
			
			rs=pstmt.executeQuery();
			
			while(rs.next()) {
				result.add(rs.getInt("acc_code"));
			}
			
		}catch(Exception e) {
			e.printStackTrace();
		}finally {
			try {
				if(con != null) con.close();
				if(rs != null) rs.close();
				if(pstmt != null) pstmt.close();				
			}catch(Exception e) {e.printStackTrace();}
		}
		return result;
	}
	

	// mypage에 찜한 목록 볼 수 있는 메서드
	public ArrayList<WishListDTO> myWishList(String user_email, int startRow, int pageSize){
		ArrayList<WishListDTO> wlist = new ArrayList<WishListDTO>();
		
		Connection con = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null; 
		try {
			
			con = Util.getConnection();
			// sql문
			String sql = "select w.wish_code, w.user_code, w.acc_code, u.user_email, a.acc_name, a.acc_type, "
					+ "a.acc_address, a.acc_facility, a.acc_checkinTime, a.acc_checkoutTime, a.acc_chk_del, a.acc_img "
					+ "from wishlist w inner join user u on w.user_code = u.user_code "
					+ "inner join accommodation a on w.acc_code = a.acc_code "
					+ "where u.user_email = ? "
					+ "and a.acc_chk_del = 0 "
					+ "order by w.wish_code desc limit ?,?";
			pstmt = con.prepareStatement(sql);
			// ? 에 값 매핑
			pstmt.setString(1, user_email);
			pstmt.setInt(2, startRow);
			pstmt.setInt(3, pageSize);
			rs = pstmt.executeQuery();
			while(rs.next()) {
				WishListDTO wdto = new WishListDTO();
				wdto.setWish_code(rs.getInt(1));
				wdto.setUser_code(rs.getInt(2));
				wdto.setAcc_code(rs.getInt(3));
				wdto.setUser_email(rs.getString(4));
				wdto.setAcc_name(rs.getString(5));
				wdto.setAcc_type(rs.getString(6));
				wdto.setAcc_address(rs.getString(7));
				wdto.setAcc_facility(rs.getString(8));
				wdto.setAcc_checkinTime(rs.getString(9));
				wdto.setAcc_checkoutTime(rs.getString(10));
				wdto.setAcc_chk_del(rs.getInt(11));
				wdto.setAcc_img(rs.getString(12));
				
				wlist.add(wdto);
			}
		}catch(Exception e) {
			e.printStackTrace();
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				if(con!=null) {con.close();}
			}catch(Exception e) {e.printStackTrace();}
		}
		return wlist;
	}
	
	// mypage에 찜한 목록 볼 수 있는 전체 개수 구하는 메서드
	public int countMyWishlist(String user_email) {
		
		Connection con = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null; 
		int count = 0;
		try {
			
			con = Util.getConnection();
			// sql문
			String sql = "select count(*) from wishlist w inner join user u "
					+ "on w.user_code = u.user_code "
					+ "inner join accommodation a on w.acc_code = a.acc_code "
					+ "where u.user_email = ? and a.acc_chk_del = 0 ";
			pstmt = con.prepareStatement(sql);
			// ? 에 값 매핑
			pstmt.setString(1, user_email);
			rs = pstmt.executeQuery();
			if(rs.next()) {
				count = rs.getInt(1);
			}
		}catch(Exception e) {
			e.printStackTrace();
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				if(con!=null) {con.close();}
			}catch(Exception e) {e.printStackTrace();}
		}	
		return count;
	}
	
	// 찜 리스트 삭제하기 (업데이트 방식 아님)
	public void deleteMywish(int wish_code) {
		Connection con = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try {

			con = Util.getConnection();
			// sql문
			String sql = "delete from wishlist where wish_code = ?";
			pstmt = con.prepareStatement(sql);
			// ? 에 값 매핑
			pstmt.setInt(1, wish_code);
			// 데이터베이스 실행
			pstmt.executeUpdate();
		}catch(Exception e) {
			e.printStackTrace();
		}finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				if(con!=null) {con.close();}
			}catch(Exception e) {e.printStackTrace(); }
		}
	}	
	// 한 숙소를 찜 회원의 리스트에 추가하는 메서드 (26년 12월 19일 수정 - 중복 방지)
	public void addWishList(String user_email, int acc_code){

		User_change uc = new User_change();
		int user_code = uc.email_to_code(user_email);

		Connection con = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		int count = 0;

		try {
			con = Util.getConnection();

			// 이미 찜한 숙소인지 확인하는 단계
			String sql = "select count(*) from wishlist where user_code = ? and acc_code = ?";
			// 실행객체 생성
			pstmt = con.prepareStatement(sql);
			// ?에 매핑
			pstmt.setInt(1, user_code);
			pstmt.setInt(2, acc_code);
			// 실행
			rs = pstmt.executeQuery();

			if(rs.next()) {
				count = rs.getInt(1);
			}

			rs.close();
			pstmt.close();

			// count가 0일 때(찜한 내역이 없을 때)만 인서트 실행
			if(count == 0) {
				String sql02 = "insert into wishlist values (null,?,?)";
				// 실행객체 생성
				pstmt = con.prepareStatement(sql02);
				// ?에 매핑
				pstmt.setInt(1, user_code);
				pstmt.setInt(2, acc_code);
				// 데이터베이스 실행
				pstmt.executeUpdate();
			} else {
				System.out.println("이미 찜한 숙소입니다!");
			}

		}catch(Exception e) {
			e.printStackTrace();
			System.out.println("찜 추가 실패!");
		}finally {
			try {
				if(rs != null) rs.close();
				if(pstmt != null) pstmt.close();
				if(con != null) con.close();
			}catch(Exception e) {e.printStackTrace();}
		}
	}

	// 숙소 페이지에서 acc_code로 찜 해제하는 메서드(이미 찜 되어 있는 경우)
	public void deleteWishByAcc(String user_email, int acc_code) {
		User_change uc = new User_change();
		int user_code = uc.email_to_code(user_email);

		Connection con = null;
		PreparedStatement pstmt = null;

		try {
			con = Util.getConnection();
			String sql = "delete from wishlist where user_code = ? and acc_code = ?";
			pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, user_code);
			pstmt.setInt(2, acc_code);
			pstmt.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				if (con != null) con.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
}