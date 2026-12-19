
package com.livebar.reservation.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.livebar.reservation.dto.ReservationRequest;
import com.livebar.reservation.dto.ReservationResponse;
import com.livebar.reservation.entity.Reservation;
import com.livebar.reservation.entity.User;
import com.livebar.reservation.repository.ReservationRepository;
import com.livebar.reservation.repository.UserRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    // コンストラクタ
    public ReservationService(
            ReservationRepository reservationRepository,
            UserRepository userRepository) {

        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    // 予約登録処理
    @Transactional
    public ReservationResponse createReservation(
            ReservationRequest request,
            String email) {

        // ① ログインユーザーを取得
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "ログインユーザーが見つかりません。"));

        // ② 利用日をチェック
        if (request.getReservationDate() == null
                || request.getReservationDate().isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "利用日は今日以降の日付を指定してください。");
        }

        // ③ 利用時間をチェック
        LocalTime startTime = request.getStartTime();
        LocalTime endTime = request.getEndTime();

        if (startTime == null || endTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "開始時刻と終了時刻を入力してください。");
        }

        if (startTime.isBefore(LocalTime.of(17, 0))
                || !startTime.isBefore(LocalTime.of(23, 0))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "開始時刻は17:00以降23:00未満で指定してください。");
        }

        if (endTime.isAfter(LocalTime.of(23, 0))
                || !endTime.isAfter(LocalTime.of(17, 0))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "終了時刻は17:00より後、23:00までで指定してください。");
        }

        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "終了時刻は開始時刻より後にしてください。");
        }

        // ④ 同じ利用日の予約を確認
        List<String> activeStatuses = List.of(
                "PENDING",
                "CONFIRMED"
        );

        boolean exists = reservationRepository
                .existsByReservationDateAndStatusIn(
                        request.getReservationDate(),
                        activeStatuses
                );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "この日はすでに予約が入っています。");
        }

        // ⑤ 予約情報をEntityに設定
        Reservation reservation = new Reservation();

        reservation.setUser(user);
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setEventName(request.getEventName().trim());
        reservation.setRepresentativeName(
                request.getRepresentativeName().trim());
        reservation.setContactInfo(request.getContactInfo().trim());
        reservation.setNote(
                request.getNote() == null ? null : request.getNote().trim());

        // ⑥ 仮予約としてMySQLに登録
        // statusとrequestedAtはReservationの@PrePersistで設定
        Reservation savedReservation =
                reservationRepository.save(reservation);

        // ⑦ Reactに返すレスポンスを作成
        return new ReservationResponse(
                savedReservation.getId(),
                savedReservation.getReservationDate(),
                savedReservation.getStartTime(),
                savedReservation.getEndTime(),
                savedReservation.getEventName(),
                savedReservation.getRepresentativeName(),
                savedReservation.getContactInfo(),
                savedReservation.getNote(),
                savedReservation.getStatus(),
                savedReservation.getRequestedAt()
        );
    }
    
    // 自分の予約一覧を取得
    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(String email){
    	// ① ログインユーザーを取得
    	User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(
    			HttpStatus.UNAUTHORIZED,
                "ログインユーザーが見つかりません。"
    			));
    	
    	// ② ユーザーIDを取得
        Long userId = user.getId();
        
        // ③ ユーザーIDに一致する予約一覧を取得
        List<Reservation> reservations =
                reservationRepository
                        .findByUser_IdOrderByReservationDateDesc(userId);
        
        // ④ ReservationをReservationResponseに変換
        return reservations.stream().map(reservation -> new ReservationResponse(
        		reservation.getId(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getEventName(),
                reservation.getRepresentativeName(),
                reservation.getContactInfo(),
                reservation.getNote(),
                reservation.getStatus(),
                reservation.getRequestedAt()
        		)).toList();
    }
    
    // 管理者用：全ユーザーの予約一覧を取得
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations(){
    	// ① 全ユーザーの予約情報を取得
    	List<Reservation> reservations =
    	reservationRepository.findAllByOrderByReservationDateAscStartTimeAsc();
    	// ② ReservationをReservationResponseに変換
    	return reservations.stream()
    			.map(reservation -> new ReservationResponse(
    					reservation.getId(),
                        reservation.getReservationDate(),
                        reservation.getStartTime(),
                        reservation.getEndTime(),
                        reservation.getEventName(),
                        reservation.getRepresentativeName(),
                        reservation.getContactInfo(),
                        reservation.getNote(),
                        reservation.getStatus(),
                        reservation.getRequestedAt()
    					))
    			.toList();
    }
    
    // 管理者用：予約詳細を取得
    @Transactional(readOnly = true)
    public ReservationResponse getAdminReservationDetail(Long reservationId) {
    	// ① 予約IDから予約情報を取得
    	Reservation reservation = reservationRepository.findById(reservationId)
    			.orElseThrow(() -> new ResponseStatusException(
    					HttpStatus.NOT_FOUND,
                        "予約情報が見つかりません。"
    					));
    	// ② ReservationをReservationResponseに変換
    	return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getEventName(),
                reservation.getRepresentativeName(),
                reservation.getContactInfo(),
                reservation.getNote(),
                reservation.getStatus(),
                reservation.getRequestedAt()
        );
    }
    
    // 管理者用：仮予約を承認
    @Transactional
    public ReservationResponse approveReservation(Long reservationId) {
    	// ① 予約情報を取得
    	Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "予約情報が見つかりません。"));
    	// ② 仮予約であることを確認
    	if(!"PENDING".equals(reservation.getStatus())) {
    		throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "仮予約以外の予約は承認できません。");
    	}
    	// ③ 同じ予約日に他の有効な予約が存在するか確認
    	List<String> activeStatuses = List.of(
    			"PENDING",
                "CONFIRMED"
    			);
    	boolean exists = reservationRepository
                .existsByReservationDateAndStatusInAndIdNot(
                        reservation.getReservationDate(),
                        activeStatuses,
                        reservationId
                );
    	if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "同じ予約日に別の有効な予約が存在するため、承認できません。");
        }
    	// ④ 予約状態を本予約に変更
    	reservation.setStatus("CONFIRMED");
    	// ⑤ MySQLに保存
    	Reservation approvedReservation =
                reservationRepository.save(reservation);
    	// ⑥ レスポンスを返す
        return new ReservationResponse(
                approvedReservation.getId(),
                approvedReservation.getReservationDate(),
                approvedReservation.getStartTime(),
                approvedReservation.getEndTime(),
                approvedReservation.getEventName(),
                approvedReservation.getRepresentativeName(),
                approvedReservation.getContactInfo(),
                approvedReservation.getNote(),
                approvedReservation.getStatus(),
                approvedReservation.getRequestedAt()
        );
    }
    
    // 管理者用：仮予約を却下
    @Transactional
    public ReservationResponse rejectReservation(Long reservationId) {

        // ① 予約情報を取得
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "予約情報が見つかりません。"));

        // ② 仮予約であることを確認
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "仮予約以外の予約は却下できません。");
        }

        // ③ 予約状態を却下に変更
        reservation.setStatus("REJECTED");

        // ④ MySQLに保存
        Reservation rejectedReservation =
                reservationRepository.save(reservation);

        // ⑤ レスポンスを返す
        return new ReservationResponse(
                rejectedReservation.getId(),
                rejectedReservation.getReservationDate(),
                rejectedReservation.getStartTime(),
                rejectedReservation.getEndTime(),
                rejectedReservation.getEventName(),
                rejectedReservation.getRepresentativeName(),
                rejectedReservation.getContactInfo(),
                rejectedReservation.getNote(),
                rejectedReservation.getStatus(),
                rejectedReservation.getRequestedAt()
        );
    }
    

    // 管理者用：予約情報を更新
    @Transactional
    public ReservationResponse updateAdminReservation(
            Long reservationId,
            ReservationRequest request) {

        // ① 予約情報を取得
        Reservation reservation =
                reservationRepository.findById(reservationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "予約情報が見つかりません。"));

        // ② 編集可能なステータスか確認
        if (!"PENDING".equals(reservation.getStatus())
                && !"CONFIRMED".equals(reservation.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "仮予約または本予約以外の予約は編集できません。");
        }

        // ③ 利用日をチェック
        if (request.getReservationDate() == null
                || request.getReservationDate().isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "利用日は今日以降の日付を指定してください。");
        }

        // ④ 利用時間をチェック
        LocalTime startTime = request.getStartTime();
        LocalTime endTime = request.getEndTime();

        if (startTime == null || endTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "開始時刻と終了時刻を入力してください。");
        }

        if (startTime.isBefore(LocalTime.of(17, 0))
                || !startTime.isBefore(LocalTime.of(23, 0))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "開始時刻は17:00以降23:00未満で指定してください。");
        }

        if (endTime.isAfter(LocalTime.of(23, 0))
                || !endTime.isAfter(LocalTime.of(17, 0))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "終了時刻は17:00より後、23:00までで指定してください。");
        }

        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "終了時刻は開始時刻より後にしてください。");
        }

        // ⑤ 他の有効な予約と予約日が重複していないか確認
        List<String> activeStatuses = List.of(
                "PENDING",
                "CONFIRMED"
        );

        boolean exists = reservationRepository
                .existsByReservationDateAndStatusInAndIdNot(
                        request.getReservationDate(),
                        activeStatuses,
                        reservationId
                );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "この日はすでに別の予約が入っています。");
        }

        // ⑥ 予約情報を更新
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setEventName(request.getEventName().trim());
        reservation.setRepresentativeName(
                request.getRepresentativeName().trim());
        reservation.setContactInfo(request.getContactInfo().trim());
        reservation.setNote(
                request.getNote() == null
                        ? null
                        : request.getNote().trim());

        // ⑦ MySQLに保存
        Reservation updatedReservation =
                reservationRepository.save(reservation);

        // ⑧ 更新結果を返す
        return new ReservationResponse(
                updatedReservation.getId(),
                updatedReservation.getReservationDate(),
                updatedReservation.getStartTime(),
                updatedReservation.getEndTime(),
                updatedReservation.getEventName(),
                updatedReservation.getRepresentativeName(),
                updatedReservation.getContactInfo(),
                updatedReservation.getNote(),
                updatedReservation.getStatus(),
                updatedReservation.getRequestedAt()
        );
    }

    
    
    // 自分の予約詳細を取得
    @Transactional(readOnly = true)
    public ReservationResponse getMyReservationDetail(
    		Long reservationId,
    		String email
    		) {
    	// ① ログインユーザーを取得
    	User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(
	    			HttpStatus.UNAUTHORIZED,
	                "ログインユーザーが見つかりません。"
    			));
    	
    	// ② 予約IDとユーザーIDが一致する予約を取得
    	Reservation reservation = reservationRepository.findByIdAndUser_id(reservationId, user.getId())
    			.orElseThrow(() -> new ResponseStatusException(
    					HttpStatus.NOT_FOUND,
                        "予約情報が見つかりません。"
    					));
    	// ③ ReservationをReservationResponseに変換
    	return new ReservationResponse(
    			reservation.getId(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getEventName(),
                reservation.getRepresentativeName(),
                reservation.getContactInfo(),
                reservation.getNote(),
                reservation.getStatus(),
                reservation.getRequestedAt()
    			);
    }
   
    // 自分の仮予約を更新
    @Transactional
    public ReservationResponse updateMyReservation(
            Long reservationId,
            ReservationRequest request,
            String email) {

        // ① ログインユーザーを取得
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "ログインユーザーが見つかりません。"));

        // ② 予約IDとユーザーIDが一致する予約を取得
        Reservation reservation =
                reservationRepository.findByIdAndUser_id(
                        reservationId,
                        user.getId()
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "予約情報が見つかりません。"));

        // ③ 仮予約であることを確認
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "仮予約以外の予約は編集できません。");
        }

        // ④ 利用日をチェック
        if (request.getReservationDate() == null
                || request.getReservationDate().isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "利用日は今日以降の日付を指定してください。");
        }

        // ⑤ 利用時間をチェック
        LocalTime startTime = request.getStartTime();
        LocalTime endTime = request.getEndTime();

        if (startTime == null || endTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "開始時刻と終了時刻を入力してください。");
        }

        if (startTime.isBefore(LocalTime.of(17, 0))
                || !startTime.isBefore(LocalTime.of(23, 0))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "開始時刻は17:00以降23:00未満で指定してください。");
        }

        if (endTime.isAfter(LocalTime.of(23, 0))
                || !endTime.isAfter(LocalTime.of(17, 0))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "終了時刻は17:00より後、23:00までで指定してください。");
        }

        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "終了時刻は開始時刻より後にしてください。");
        }

        // ⑥ 予約日の重複を確認
        List<String> activeStatuses = List.of(
                "PENDING",
                "CONFIRMED"
        );

        boolean exists = reservationRepository
                .existsByReservationDateAndStatusInAndIdNot(
                        request.getReservationDate(),
                        activeStatuses,
                        reservationId
                );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "この日はすでに予約が入っています。");
        }

        // ⑦ 予約情報を更新
        reservation.setReservationDate(
                request.getReservationDate());

        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);

        reservation.setEventName(
                request.getEventName().trim());

        reservation.setRepresentativeName(
                request.getRepresentativeName().trim());

        reservation.setContactInfo(
                request.getContactInfo().trim());

        reservation.setNote(
                request.getNote() == null
                        ? null
                        : request.getNote().trim());

        // ⑧ MySQLに更新内容を保存
        Reservation updatedReservation =
                reservationRepository.save(reservation);

        // ⑨ Reactに返すレスポンスを作成
        return new ReservationResponse(
                updatedReservation.getId(),
                updatedReservation.getReservationDate(),
                updatedReservation.getStartTime(),
                updatedReservation.getEndTime(),
                updatedReservation.getEventName(),
                updatedReservation.getRepresentativeName(),
                updatedReservation.getContactInfo(),
                updatedReservation.getNote(),
                updatedReservation.getStatus(),
                updatedReservation.getRequestedAt()
        );
    }


    // 自分の仮予約をキャンセル
    @Transactional
    public ReservationResponse cancelMyReservation(
            Long reservationId,
            String email) {

        // ① ログインユーザーを取得
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "ログインユーザーが見つかりません。"));

        // ② 予約IDとユーザーIDが一致する予約を取得
        Reservation reservation =
                reservationRepository.findByIdAndUser_id(
                        reservationId,
                        user.getId()
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "予約情報が見つかりません。"));

        // ③ 仮予約であることを確認
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "仮予約以外の予約はキャンセルできません。");
        }

        // ④ 予約ステータスをキャンセル済みに変更
        reservation.setStatus("CANCELLED");

        // ⑤ MySQLに更新内容を保存
        Reservation cancelledReservation =
                reservationRepository.save(reservation);

        // ⑥ Reactに返すレスポンスを作成
        return new ReservationResponse(
                cancelledReservation.getId(),
                cancelledReservation.getReservationDate(),
                cancelledReservation.getStartTime(),
                cancelledReservation.getEndTime(),
                cancelledReservation.getEventName(),
                cancelledReservation.getRepresentativeName(),
                cancelledReservation.getContactInfo(),
                cancelledReservation.getNote(),
                cancelledReservation.getStatus(),
                cancelledReservation.getRequestedAt()
        );
    }

    
}
